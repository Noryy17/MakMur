const mysql = require('mysql2/promise')
const fs = require('node:fs')
const { database } = require('./config')

async function init() {
  const { database: name, ...options } = database
  const connection = await mysql.createConnection({ ...options, multipleStatements: true })
  try {
    const db = mysql.escapeId(name)
    await connection.query('CREATE DATABASE IF NOT EXISTS ' + db + ' CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci')
    await connection.query('USE ' + db)
    await connection.query(fs.readFileSync('sql/001_user.sql', 'utf8'))
    await connection.query('SELECT user_id, name, email, password_hash, role, refresh_token_hash, refresh_expires_at FROM `user` LIMIT 0')
    await connection.query(fs.readFileSync('sql/002_catalog.sql', 'utf8'))
    console.log('Database ' + name + ' serta tabel user dan katalog siap.')
  } finally {
    await connection.end()
  }
}

init().catch(error => {
  console.error('Inisialisasi database gagal:', error.code || error.message)
  process.exitCode = 1
})
