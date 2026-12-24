// Menyiapkan database terpisah dan server uji. Database makmur yang asli tidak disentuh.
process.env.DB_NAME = 'makmur_test'
process.env.PORT = '3017'

const { spawn, spawnSync } = require('node:child_process')
const path = require('node:path')
const mysql = require('mysql2/promise')
const { database } = require('../src/config')

const cwd = path.join(__dirname, '..')
const base = 'http://127.0.0.1:3017/api'
let server
let connection

function run(file) {
  const result = spawnSync(process.execPath, [file], { cwd, env: process.env, encoding: 'utf8' })
  if (result.status !== 0) throw new Error(file + ' gagal: ' + result.stderr)
}

async function dropTestDatabase() {
  if (database.database !== 'makmur_test') throw new Error('Tes hanya boleh memakai makmur_test.')
  const { database: ignored, ...options } = database
  const root = await mysql.createConnection(options)
  await root.query('DROP DATABASE IF EXISTS makmur_test')
  await root.end()
}

async function start() {
  await dropTestDatabase()
  run('src/init-db.js')
  run('src/seed-catalog.js')
  connection = await mysql.createConnection(database)
  server = spawn(process.execPath, ['src/server.js'], { cwd, env: process.env, stdio: 'ignore' })
  for (let i = 0; i < 50; i++) {
    try {
      if ((await fetch(base + '/health')).ok) return
    } catch { /* server belum siap */ }
    await new Promise(resolve => setTimeout(resolve, 100))
  }
  throw new Error('Server uji tidak menyala.')
}

async function stop() {
  if (server) server.kill()
  if (connection) await connection.end()
  await dropTestDatabase()
}

// Mengirim permintaan dan mengembalikan status beserta isi JSON.
async function api(method, url, { token, body } = {}) {
  const headers = {}
  if (token) headers.Authorization = 'Bearer ' + token
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  const response = await fetch(base + url, {
    method, headers, body: body === undefined ? undefined : JSON.stringify(body)
  })
  return { status: response.status, body: await response.json() }
}

async function account(name, email, role = 'user') {
  const password = 'Contoh!Murah42'
  await api('POST', '/auth/register', { body: { name, email, password } })
  if (role === 'admin') await connection.execute("UPDATE user SET role = 'admin' WHERE email = ?", [email])
  const login = await api('POST', '/auth/login', { body: { email, password } })
  return login.body
}

const query = (sql, values) => connection.query(sql, values).then(([rows]) => rows)

module.exports = { start, stop, api, account, query }
