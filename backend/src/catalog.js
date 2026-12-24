const express = require('express')
const db = require('./db')
const searchCatalog = require('./catalog-search')

const catalog = express.Router()

catalog.get('/', async (req, res) => {
  const [places] = await db.query(
    'SELECT place_id, name, address FROM place ORDER BY name, place_id'
  )
  res.json({ places })
})

// /search harus didaftarkan sebelum /:id supaya tidak dianggap ID.
catalog.get('/search', searchCatalog)

catalog.get('/:id', async (req, res) => {
  const id = Number(req.params.id)
  if (!/^[1-9]\d*$/.test(req.params.id) || id > 4294967295) {
    return res.status(400).json({ message: 'ID tempat makan tidak valid.' })
  }
  const [places] = await db.execute(
    'SELECT place_id, name, address FROM place WHERE place_id = ?', [id]
  )
  if (places.length === 0) return res.status(404).json({ message: 'Tempat makan tidak ditemukan.' })

  const [rows] = await db.execute(
    "SELECT m.menu_id, m.name, m.price, m.photo_url, m.available, DATE_FORMAT(m.verified_at, '%Y-%m-%d') AS verified_at, c.category_id, c.name AS category_name, c.type AS category_type " +
      'FROM menu m LEFT JOIN menu_category mc ON mc.menu_id = m.menu_id ' +
      'LEFT JOIN category c ON c.category_id = mc.category_id ' +
      'WHERE m.place_id = ? ORDER BY m.name, m.menu_id, c.type, c.name',
    [id]
  )
  const menus = new Map()
  for (const row of rows) {
    if (!menus.has(row.menu_id)) {
      menus.set(row.menu_id, {
        menu_id: row.menu_id, name: row.name, price: row.price, photo_url: row.photo_url,
        available: row.available === null ? null : Boolean(row.available),
        verified_at: row.verified_at, categories: []
      })
    }
    if (row.category_id !== null) {
      menus.get(row.menu_id).categories.push({
        category_id: row.category_id, name: row.category_name, type: row.category_type
      })
    }
  }
  res.json({ place: places[0], menus: Array.from(menus.values()) })
})

module.exports = catalog
