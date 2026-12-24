const express = require('express')
const { port } = require('./config')
const db = require('./db')
const auth = require('./auth')
const catalog = require('./catalog')
const admin = require('./admin')

const app = express()
app.disable('x-powered-by')
app.use(express.json({ limit: '16kb' }))

app.get('/api/health', async (req, res) => {
  await db.query('SELECT user_id FROM user LIMIT 0')
  res.json({ message: 'MakMur API aktif', database: 'terhubung' })
})

app.use('/api/auth', auth)
app.use('/api/places', catalog)
app.use('/api/admin', admin)
app.use((req, res) => res.status(404).json({ message: 'Endpoint tidak ditemukan.' }))
app.use((error, req, res, next) => {
  if (error.status === 400 || error.status === 413) {
    return res.status(error.status).json({ message: 'Periksa format dan ukuran JSON.' })
  }
  console.error('Kesalahan server:', error.code || error.name)
  res.status(500).json({ message: 'Server gagal memproses permintaan. Coba lagi.' })
})

const server = app.listen(port, '127.0.0.1', () => {
  console.log('MakMur API berjalan di http://127.0.0.1:' + port + '/api/health')
})
server.on('error', error => {
  console.error('Server gagal berjalan:', error.code, 'Periksa PORT di .env.')
  process.exitCode = 1
})
