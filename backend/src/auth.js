const express = require('express')
const bcrypt = require('bcrypt')
const db = require('./db')
const { validateForm } = require('./validation')
const { hash, createSession, verifyToken, requireUser, rejectSession } = require('./session')
const auth = express.Router()

function invalidForm(res, errors) {
  return res.status(400).json({ message: 'Periksa kembali isian kamu.', errors })
}

auth.post('/register', async (req, res) => {
  const { name, email, password, errors } = validateForm(req.body, true)
  if (Object.keys(errors).length) return invalidForm(res, errors)

  const passwordHash = await bcrypt.hash(password, 12)
  try {
    const [result] = await db.execute(
      "INSERT INTO user (name, email, password_hash, role) VALUES (?, ?, ?, 'user')",
      [name, email, passwordHash]
    )
    res.status(201).json({
      message: 'Akun berhasil dibuat. Silakan masuk.',
      user: { user_id: result.insertId, name, email, role: 'user' }
    })
  } catch (error) {
    if (error.code === 'ER_DUP_ENTRY') {
      return res.status(409).json({ message: 'Email sudah terdaftar.', errors: { email: 'Email sudah terdaftar.' } })
    }
    throw error
  }
})

auth.post('/login', async (req, res) => {
  const { email, password, errors } = validateForm(req.body)
  if (Object.keys(errors).length) return invalidForm(res, errors)
  const [rows] = await db.execute(
    'SELECT user_id, name, email, role, password_hash FROM user WHERE email = ?', [email]
  )
  const account = rows[0]
  if (!account || !(await bcrypt.compare(password, account.password_hash))) {
    return res.status(401).json({ message: 'Email atau kata sandi salah.' })
  }

  const session = createSession(account.user_id)
  await db.execute(
    'UPDATE user SET refresh_token_hash = ?, refresh_expires_at = ? WHERE user_id = ?',
    [session.refreshHash, session.expires, account.user_id]
  )
  const { user_id, name, role } = account
  res.json({ message: 'Berhasil masuk.', user: { user_id, name, email, role }, ...session.tokens })
})

auth.get('/me', requireUser, (req, res) => {
  res.json({ user: req.user })
})

auth.post('/refresh', async (req, res) => {
  const token = req.body?.refreshToken
  const claims = verifyToken(token, 'refresh')
  if (!claims) return rejectSession(res)
  const session = createSession(claims.sub)
  // Satu token lama hanya boleh ditukar sekali, termasuk jika permintaan datang bersamaan.
  const [result] = await db.execute(
    'UPDATE user SET refresh_token_hash = ?, refresh_expires_at = ? WHERE user_id = ? AND refresh_token_hash = ? AND refresh_expires_at > UTC_TIMESTAMP()',
    [session.refreshHash, session.expires, claims.sub, hash(token)]
  )
  if (result.affectedRows !== 1) return rejectSession(res)
  res.json(session.tokens)
})

auth.post('/logout', requireUser, async (req, res) => {
  const [result] = await db.execute(
    'UPDATE user SET refresh_token_hash = NULL, refresh_expires_at = NULL WHERE user_id = ? AND refresh_token_hash = ?',
    [req.user.user_id, req.sessionHash]
  )
  if (result.affectedRows !== 1) return rejectSession(res)
  res.json({ message: 'Berhasil keluar.' })
})

module.exports = auth
