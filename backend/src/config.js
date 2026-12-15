require('dotenv').config({ quiet: true })
const env = process.env

function port(value, key) {
  const number = Number(value)
  if (!Number.isInteger(number) || number < 1 || number > 65535) {
    throw new Error('Periksa ' + key + ' di .env')
  }
  return number
}

if (!env.JWT_SECRET || env.JWT_SECRET.length < 32) {
  throw new Error('JWT_SECRET belum siap. Jalankan npm run setup saat .env belum ada.')
}
if (!env.DB_HOST || !env.DB_USER || !/^[a-zA-Z0-9_]{1,64}$/.test(env.DB_NAME || '')) {
  throw new Error('Periksa DB_HOST, DB_USER dan DB_NAME di .env.')
}

module.exports = {
  port: port(env.PORT, 'PORT'),
  secret: env.JWT_SECRET,
  database: {
    host: env.DB_HOST,
    port: port(env.DB_PORT, 'DB_PORT'),
    user: env.DB_USER,
    password: env.DB_PASSWORD || '',
    database: env.DB_NAME,
    charset: 'utf8mb4',
    timezone: 'Z',
    connectTimeout: 5000
  }
}
