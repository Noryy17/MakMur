const validator = require('validator')
const polaNama = /^\p{L}[\p{L}\p{M}]*(?:(?: +|['’-])\p{L}[\p{L}\p{M}]*)*$/u

function validateForm(body, register = false) {
  const name = typeof body?.name === 'string' ? body.name.trim() : ''
  const email = typeof body?.email === 'string' ? body.email.trim().toLowerCase() : ''
  const password = typeof body?.password === 'string' ? body.password : ''
  const errors = {}

  if (register) {
    if (!name) errors.name = 'Nama wajib diisi.'
    else if (Array.from(name).length > 100) errors.name = 'Nama maksimal 100 karakter.'
    else if (!polaNama.test(name)) {
      errors.name = 'Gunakan huruf. Spasi, tanda hubung dan apostrof boleh di antara bagian nama.'
    }
    if (Object.hasOwn(body ?? {}, 'role')) {
      errors.role = 'Role akun ditentukan oleh server.'
    }
  }
  if (!email) errors.email = 'Email wajib diisi.'
  else if (email.length > 254 || !validator.isEmail(email) || !/^[a-z0-9+_.%-]+@/i.test(email)) {
    errors.email = 'Masukkan email yang valid.'
  }
  if (!password.trim()) errors.password = 'Kata sandi wajib diisi.'
  else if (Buffer.byteLength(password, 'utf8') > 72) {
    errors.password = 'Kata sandi maksimal 72 byte. Coba kurangi jumlah karakter.'
  }
  return { name, email, password, errors }
}

module.exports = { validateForm }
