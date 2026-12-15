const fs = require('node:fs')
const { randomBytes } = require('node:crypto')

if (fs.existsSync('.env')) {
  console.log('.env sudah ada. Gunakan konfigurasi yang tersimpan.')
} else {
  const template = fs.readFileSync('.env.example', 'utf8')
  const secret = randomBytes(48).toString('hex')
  fs.writeFileSync('.env', template.replace('JWT_SECRET=', 'JWT_SECRET=' + secret), {
    flag: 'wx',
    mode: 0o600
  })
  console.log('.env dibuat. Sesuaikan DB_USER, DB_PASSWORD dan DB_PORT dengan XAMPP.')
}
