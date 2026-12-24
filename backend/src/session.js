const { createHash, randomUUID } = require('node:crypto')
const jwt = require('jsonwebtoken')
const { secret } = require('./config')
const db = require('./db')

function hash(value) {
  return createHash('sha256').update(value).digest('hex')
}

function createSession(userId) {
  const subject = String(userId)
  const refreshToken = jwt.sign({ type: 'refresh' }, secret, {
    subject, jwtid: randomUUID(), expiresIn: '7d', algorithm: 'HS256'
  })
  const refreshHash = hash(refreshToken)
  // Sid menghubungkan access token dengan sesi aktif tanpa mengirim hash database.
  const accessToken = jwt.sign({ type: 'access', sid: hash(refreshHash) }, secret, {
    subject, expiresIn: '15m', algorithm: 'HS256'
  })
  const expires = new Date(jwt.decode(refreshToken).exp * 1000)
  return { refreshHash, expires, tokens: { accessToken, refreshToken } }
}

function verifyToken(token, expectedType) {
  if (typeof token !== 'string') return null
  try {
    const payload = jwt.verify(token, secret, { algorithms: ['HS256'] })
    if (payload.type !== expectedType || !/^[1-9]\d*$/.test(payload.sub)) return null
    return payload
  } catch {
    return null
  }
}

function rejectSession(res) {
  return res.status(401).json({ message: 'Sesi tidak valid atau sudah berakhir. Silakan masuk lagi.' })
}

async function requireUser(req, res, next) {
  const token = req.get('Authorization')?.match(/^Bearer (\S+)$/i)?.[1]
  const claims = verifyToken(token, 'access')
  if (!claims) return rejectSession(res)
  const [rows] = await db.execute(
    'SELECT user_id, name, email, role, refresh_token_hash FROM user WHERE user_id = ? AND refresh_expires_at > UTC_TIMESTAMP()',
    [claims.sub]
  )
  const row = rows[0]
  if (!row?.refresh_token_hash || hash(row.refresh_token_hash) !== claims.sid) {
    return rejectSession(res)
  }
  req.user = { user_id: row.user_id, name: row.name, email: row.email, role: row.role }
  req.sessionHash = row.refresh_token_hash
  next()
}

// Dipasang setelah requireUser. Role dibaca dari database, bukan dari kiriman aplikasi.
function requireAdmin(req, res, next) {
  if (req.user.role !== 'admin') {
    return res.status(403).json({ message: 'Fitur ini khusus Admin.' })
  }
  next()
}

module.exports = { hash, createSession, verifyToken, requireUser, requireAdmin, rejectSession }
