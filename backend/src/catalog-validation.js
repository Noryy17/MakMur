const MAX_ID = 4294967295
const MAX_PRICE = 10000000

function parseId(value) {
  if (!/^[1-9]\d*$/.test(String(value)) || Number(value) > MAX_ID) return null
  return Number(value)
}

// Merapikan spasi lalu memeriksa kolom teks wajib. Pesan error disimpan ke objek errors.
function requiredText(body, key, label, max, errors) {
  const text = typeof body?.[key] === 'string' ? body[key].trim().replace(/\s+/g, ' ') : ''
  if (!text) errors[key] = label + ' wajib diisi.'
  else if (Array.from(text).length > max) errors[key] = label + ' maksimal ' + max + ' karakter.'
  else if (!/[\p{L}\p{N}]/u.test(text)) errors[key] = label + ' harus memuat huruf atau angka.'
  return text
}

function validatePlace(body) {
  const errors = {}
  const name = requiredText(body, 'name', 'Nama tempat makan', 100, errors)
  const address = requiredText(body, 'address', 'Alamat', 200, errors)
  return { name, address, errors }
}

function validateCategory(body, withType) {
  const errors = {}
  const name = requiredText(body, 'name', 'Nama kategori', 50, errors)
  const type = body?.type
  if (withType && type !== 'rasa' && type !== 'penyajian') {
    errors.type = 'Pilih jenis kategori: rasa atau penyajian.'
  }
  return { name, type, errors }
}

// Tanggal hari ini di Indonesia dalam format YYYY-MM-DD.
function today() {
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Jakarta' }).format(new Date())
}

function isRealDate(value) {
  if (typeof value !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(value)) return false
  const date = new Date(value + 'T00:00:00Z')
  return !Number.isNaN(date.getTime()) && date.toISOString().slice(0, 10) === value
}

function validateMenu(body) {
  const errors = {}
  const name = requiredText(body, 'name', 'Nama menu', 100, errors)

  const price = body?.price
  if (!Number.isInteger(price)) errors.price = 'Harga harus berupa angka bulat.'
  else if (price < 1) errors.price = 'Harga harus lebih dari 0.'
  else if (price > MAX_PRICE) errors.price = 'Harga maksimal Rp10.000.000.'

  const verifiedAt = body?.verified_at
  if (!isRealDate(verifiedAt) || verifiedAt < '2000-01-01') {
    errors.verified_at = 'Tanggal verifikasi tidak valid.'
  } else if (verifiedAt > today()) {
    errors.verified_at = 'Tanggal verifikasi tidak boleh melewati hari ini.'
  }

  const ids = body?.category_ids
  let categoryIds = []
  if (!Array.isArray(ids) || ids.length > 20 || ids.some(id => !Number.isInteger(id) || parseId(id) === null)) {
    errors.category_ids = 'Pilihan kategori tidak valid.'
  } else {
    categoryIds = [...new Set(ids)]
  }

  let photoUrl = null
  if (body?.photo_url !== undefined && body.photo_url !== null && body.photo_url !== '') {
    const text = typeof body.photo_url === 'string' ? body.photo_url.trim() : ''
    if (text.length > 500 || !/^https:\/\/\S+$/i.test(text) || !URL.canParse(text)) {
      errors.photo_url = 'Tautan foto harus diawali https:// dan maksimal 500 karakter.'
    } else {
      photoUrl = text
    }
  }

  return { name, price, verifiedAt, categoryIds, photoUrl, errors }
}

module.exports = { parseId, validatePlace, validateCategory, validateMenu, today }
