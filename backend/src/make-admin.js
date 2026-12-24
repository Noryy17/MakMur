const db = require('./db')

// Pemakaian di laptop pengembang: npm run admin:grant -- email@contoh.com
// Tidak ada endpoint untuk menjadi Admin, jadi hanya pemilik server yang bisa melakukannya.
async function grant() {
  const email = (process.argv[2] || '').trim().toLowerCase()
  if (!email) throw new Error('Tulis email akunnya. Contoh: npm run admin:grant -- email@contoh.com')
  const [result] = await db.execute("UPDATE user SET role = 'admin' WHERE email = ?", [email])
  if (result.affectedRows === 0) throw new Error('Akun belum ada. Daftar dulu lewat aplikasi, lalu ulangi.')
  console.log(email + ' sekarang menjadi Admin.')
}

grant().catch(error => {
  console.error('Gagal:', error.code || error.message)
  process.exitCode = 1
}).finally(() => db.end())
