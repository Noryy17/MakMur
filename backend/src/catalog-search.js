const db = require('./db')

// Batas harga sesuai SRS 3.3 (REQ-CAT-003).
const PRICE_LIMITS = ['15000', '25000', '35000']

// Mengubah teks ID kategori dari URL menjadi angka. Hasil null berarti tidak valid.
function categoryId(value) {
  if (typeof value !== 'string' || !/^[1-9]\d*$/.test(value) || Number(value) > 4294967295) {
    return null
  }
  return Number(value)
}

// GET /api/places/search?q=&taste=&serving=&maxPrice=
// Semua filter yang aktif harus cocok pada menu yang sama.
async function searchCatalog(req, res) {
  const { q = '', taste, serving, maxPrice } = req.query
  const tasteId = categoryId(taste)
  const servingId = categoryId(serving)
  if (typeof q !== 'string' || q.length > 100 ||
      (taste !== undefined && tasteId === null) ||
      (serving !== undefined && servingId === null) ||
      (maxPrice !== undefined && !PRICE_LIMITS.includes(maxPrice))) {
    return res.status(400).json({ message: 'Pencarian atau filter tidak valid.' })
  }

  const keyword = q.trim()
  const price = maxPrice === undefined ? null : Number(maxPrice)

  // Daftar kategori selalu dikirim supaya Android bisa menampilkan pilihan filter.
  const [categories] = await db.query(
    'SELECT category_id, name, type FROM category ORDER BY type, name'
  )
  const invalidTaste = tasteId !== null &&
    !categories.some(c => c.category_id === tasteId && c.type === 'rasa')
  const invalidServing = servingId !== null &&
    !categories.some(c => c.category_id === servingId && c.type === 'penyajian')
  if (invalidTaste || invalidServing) {
    return res.status(400).json({ message: 'Kategori tidak sesuai. Reset filter dan coba lagi.' })
  }

  const conditions = []
  const values = []
  if (keyword) {
    // Cocok dengan nama menu atau nama tempat makan (REQ-PLACE-003, REQ-MENU-005).
    conditions.push('(LOCATE(?, m.name) > 0 OR LOCATE(?, p.name) > 0)')
    values.push(keyword, keyword)
  }
  for (const selectedId of [tasteId, servingId]) {
    if (selectedId !== null) {
      conditions.push(
        'EXISTS (SELECT 1 FROM menu_category mc WHERE mc.menu_id = m.menu_id AND mc.category_id = ?)'
      )
      values.push(selectedId)
    }
  }
  if (price !== null) {
    // Harga tepat di batas tetap ikut (inklusif).
    conditions.push('m.price <= ?')
    values.push(price)
  }
  const where = conditions.length ? ' WHERE ' + conditions.join(' AND ') : ''
  const [menus] = await db.execute(
    'SELECT m.menu_id, m.name, m.price, p.place_id, p.name AS place_name ' +
    'FROM menu m JOIN place p ON p.place_id = m.place_id' + where +
    ' ORDER BY m.price, m.name, m.menu_id',
    values
  )

  // Warung tanpa menu tetap bisa ditemukan lewat nama ketika filter tidak aktif.
  let places = []
  if (keyword && tasteId === null && servingId === null && price === null) {
    const [matches] = await db.execute(
      'SELECT place_id, name, address FROM place WHERE LOCATE(?, name) > 0 ORDER BY name, place_id',
      [keyword]
    )
    places = matches
  }

  res.json({ categories, places, menus })
}

module.exports = searchCatalog
