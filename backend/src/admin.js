const express = require('express')
const db = require('./db')
const transaction = require('./transaction')
const { requireUser, requireAdmin } = require('./session')
const { parseId, validatePlace, validateCategory, validateMenu } = require('./catalog-validation')

const admin = express.Router()

// Berlaku untuk semua rute di file ini: tanpa sesi 401, bukan Admin 403.
admin.use(requireUser, requireAdmin)

// Memeriksa :id satu kali untuk semua rute yang memakainya.
admin.param('id', (req, res, next, value) => {
  req.id = parseId(value)
  if (req.id === null) return res.status(400).json({ message: 'ID tidak valid.' })
  next()
})

function invalid(res, errors) {
  return res.status(400).json({ message: 'Periksa kembali isian kamu.', errors })
}

// Error yang memang disengaja, supaya transaksi dibatalkan lalu pesannya sampai ke aplikasi.
class Rejected extends Error {
  constructor(status, message, errors) {
    super(message)
    this.httpStatus = status
    this.errors = errors
  }
}

// ---------- Tempat makan ----------

async function rejectDuplicatePlace(connection, name, address, exceptId) {
  const [rows] = await connection.execute(
    'SELECT place_id FROM place WHERE name = ? AND address = ? AND place_id <> ? LIMIT 1',
    [name, address, exceptId]
  )
  if (rows.length) {
    throw new Rejected(409, 'Tempat makan dengan nama dan alamat ini sudah ada.')
  }
}

admin.post('/places', async (req, res) => {
  const { name, address, errors } = validatePlace(req.body)
  if (Object.keys(errors).length) return invalid(res, errors)
  await rejectDuplicatePlace(db, name, address, 0)
  const [result] = await db.execute('INSERT INTO place (name, address) VALUES (?, ?)', [name, address])
  res.status(201).json({ message: 'Tempat makan ditambahkan.', place: { place_id: result.insertId, name, address } })
})

admin.put('/places/:id', async (req, res) => {
  const { name, address, errors } = validatePlace(req.body)
  if (Object.keys(errors).length) return invalid(res, errors)
  await rejectDuplicatePlace(db, name, address, req.id)
  const [result] = await db.execute(
    'UPDATE place SET name = ?, address = ? WHERE place_id = ?', [name, address, req.id]
  )
  if (result.affectedRows === 0) throw new Rejected(404, 'Tempat makan tidak ditemukan.')
  res.json({ message: 'Perubahan disimpan.', place: { place_id: req.id, name, address } })
})

admin.delete('/places/:id', async (req, res) => {
  await transaction(async connection => {
    const [places] = await connection.execute('SELECT place_id FROM place WHERE place_id = ? FOR UPDATE', [req.id])
    if (places.length === 0) throw new Rejected(404, 'Tempat makan tidak ditemukan.')
    // Menu tidak ikut terhapus diam-diam. Admin harus menghapusnya lebih dulu.
    const [[{ total }]] = await connection.execute('SELECT COUNT(*) AS total FROM menu WHERE place_id = ?', [req.id])
    if (total > 0) {
      throw new Rejected(409, 'Tempat makan ini masih punya ' + total + ' menu. Hapus menunya dulu.')
    }
    await connection.execute('DELETE FROM place WHERE place_id = ?', [req.id])
  })
  res.json({ message: 'Tempat makan dihapus.' })
})

// ---------- Kategori ----------

admin.get('/categories', async (req, res) => {
  const [categories] = await db.query(
    'SELECT c.category_id, c.name, c.type, COUNT(mc.menu_id) AS menu_count ' +
    'FROM category c LEFT JOIN menu_category mc ON mc.category_id = c.category_id ' +
    'GROUP BY c.category_id, c.name, c.type ORDER BY c.type, c.name'
  )
  res.json({ categories })
})

function rejectDuplicateCategory(error) {
  if (error.code !== 'ER_DUP_ENTRY') throw error
  throw new Rejected(409, 'Kategori ini sudah ada.', { name: 'Kategori ini sudah ada.' })
}

admin.post('/categories', async (req, res) => {
  const { name, type, errors } = validateCategory(req.body, true)
  if (Object.keys(errors).length) return invalid(res, errors)
  const [result] = await db.execute('INSERT INTO category (name, type) VALUES (?, ?)', [name, type])
    .catch(rejectDuplicateCategory)
  res.status(201).json({ message: 'Kategori ditambahkan.', category: { category_id: result.insertId, name, type, menu_count: 0 } })
})

// Jenis kategori tidak bisa diubah supaya menu yang sudah terhubung tidak salah kelompok.
admin.put('/categories/:id', async (req, res) => {
  const { name, errors } = validateCategory(req.body, false)
  if (Object.keys(errors).length) return invalid(res, errors)
  const [result] = await db.execute('UPDATE category SET name = ? WHERE category_id = ?', [name, req.id])
    .catch(rejectDuplicateCategory)
  if (result.affectedRows === 0) throw new Rejected(404, 'Kategori tidak ditemukan.')
  res.json({ message: 'Perubahan disimpan.' })
})

// Hanya relasi di menu_category yang ikut hilang (ON DELETE CASCADE). Menunya tetap ada.
admin.delete('/categories/:id', async (req, res) => {
  const [result] = await db.execute('DELETE FROM category WHERE category_id = ?', [req.id])
  if (result.affectedRows === 0) throw new Rejected(404, 'Kategori tidak ditemukan.')
  res.json({ message: 'Kategori dihapus.' })
})

// ---------- Menu ----------

async function saveMenuCategories(connection, menuId, categoryIds) {
  await connection.execute('DELETE FROM menu_category WHERE menu_id = ?', [menuId])
  if (categoryIds.length === 0) return
  const [found] = await connection.query('SELECT category_id FROM category WHERE category_id IN (?)', [categoryIds])
  if (found.length !== categoryIds.length) {
    const text = 'Ada kategori yang sudah dihapus. Muat ulang lalu pilih lagi.'
    throw new Rejected(400, text, { category_ids: text })
  }
  await connection.query(
    'INSERT INTO menu_category (menu_id, category_id) VALUES ?', [categoryIds.map(id => [menuId, id])]
  )
}

admin.post('/places/:id/menus', async (req, res) => {
  const { name, price, verifiedAt, categoryIds, photoUrl, errors } = validateMenu(req.body)
  if (Object.keys(errors).length) return invalid(res, errors)
  const menuId = await transaction(async connection => {
    const [places] = await connection.execute('SELECT place_id FROM place WHERE place_id = ? FOR UPDATE', [req.id])
    if (places.length === 0) throw new Rejected(404, 'Tempat makan tidak ditemukan.')
    const [result] = await connection.execute(
      'INSERT INTO menu (place_id, name, price, photo_url, verified_at) VALUES (?, ?, ?, ?, ?)',
      [req.id, name, price, photoUrl, verifiedAt]
    )
    await saveMenuCategories(connection, result.insertId, categoryIds)
    return result.insertId
  })
  res.status(201).json({ message: 'Menu ditambahkan.', menu_id: menuId })
})

admin.put('/menus/:id', async (req, res) => {
  const { name, price, verifiedAt, categoryIds, photoUrl, errors } = validateMenu(req.body)
  if (Object.keys(errors).length) return invalid(res, errors)
  await transaction(async connection => {
    const [result] = await connection.execute(
      'UPDATE menu SET name = ?, price = ?, photo_url = ?, verified_at = ? WHERE menu_id = ?',
      [name, price, photoUrl, verifiedAt, req.id]
    )
    if (result.affectedRows === 0) throw new Rejected(404, 'Menu tidak ditemukan.')
    await saveMenuCategories(connection, req.id, categoryIds)
  })
  res.json({ message: 'Perubahan disimpan.' })
})

admin.delete('/menus/:id', async (req, res) => {
  const [result] = await db.execute('DELETE FROM menu WHERE menu_id = ?', [req.id])
  if (result.affectedRows === 0) throw new Rejected(404, 'Menu tidak ditemukan.')
  res.json({ message: 'Menu dihapus.' })
})

// Mengubah Rejected menjadi jawaban JSON. Error lain diteruskan ke server.js.
admin.use((error, req, res, next) => {
  if (!(error instanceof Rejected)) return next(error)
  res.status(error.httpStatus).json({ message: error.message, ...(error.errors && { errors: error.errors }) })
})

module.exports = admin
