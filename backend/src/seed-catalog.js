const db = require('./db')

// Data rekaan untuk demo lokal. Jangan dipakai sebagai rekomendasi warung sungguhan.
const samplePlaces = [
  {
    name: 'Demo Warung Nasi Pojok',
    address: 'Contoh alamat — Area kampus UMY',
    menus: [
      { name: 'Nasi Ayam Goreng', price: 15000, categories: ['Asin & Gurih', 'Goreng'] },
      { name: 'Nasi Telur Balado', price: 12000, categories: ['Pedas'] }
    ]
  },
  {
    name: 'Demo Kedai Kuah Kampus',
    address: 'Contoh alamat — Area Kasihan, Bantul',
    menus: [
      { name: 'Soto Ayam', price: 14000, categories: ['Asin & Gurih', 'Kuah'] },
      { name: 'Bakso Kuah', price: 25000, categories: ['Asin & Gurih', 'Kuah'] },
      { name: 'Es Teh Manis', price: 4000, categories: ['Manis'] }
    ]
  }
]
const categories = [
  ['rasa', 'Pedas'], ['rasa', 'Manis'], ['rasa', 'Asin & Gurih'],
  ['penyajian', 'Goreng'], ['penyajian', 'Kuah']
]

async function seed() {
  const connection = await db.getConnection()
  try {
    await connection.beginTransaction()
    for (const [type, name] of categories) {
      await connection.execute(
        'INSERT INTO category (type, name) VALUES (?, ?) ON DUPLICATE KEY UPDATE name = name',
        [type, name]
      )
    }
    const categoryIds = new Map()
    const [catalogCategories] = await connection.query('SELECT category_id, type, name FROM category')
    for (const [type, name] of categories) {
      categoryIds.set(name, catalogCategories.find(row => row.name === name && row.type === type).category_id)
    }
    for (const sample of samplePlaces) {
      const [matches] = await connection.execute(
        'SELECT place_id FROM place WHERE name = ? AND address = ? ORDER BY place_id LIMIT 1 FOR UPDATE',
        [sample.name, sample.address]
      )
      let placeId = matches[0]?.place_id
      if (!placeId) {
        const [inserted] = await connection.execute(
          'INSERT INTO place (name, address) VALUES (?, ?)', [sample.name, sample.address]
        )
        placeId = inserted.insertId
      }
      for (const menu of sample.menus) {
        const [matches] = await connection.execute(
          'SELECT menu_id FROM menu WHERE place_id = ? AND name = ? LIMIT 1',
          [placeId, menu.name]
        )
        if (matches.length) continue
        const [inserted] = await connection.execute(
          'INSERT INTO menu (place_id, name, price, verified_at) VALUES (?, ?, ?, ?)',
          [placeId, menu.name, menu.price, '2026-12-15']
        )
        for (const category of menu.categories) {
          await connection.execute(
            'INSERT INTO menu_category (menu_id, category_id) VALUES (?, ?)',
            [inserted.insertId, categoryIds.get(category)]
          )
        }
      }
    }
    await connection.commit()
    console.log('Katalog demo siap. Data yang sudah ada dipertahankan.')
  } catch (error) {
    await connection.rollback()
    throw error
  } finally {
    connection.release()
  }
}

seed().catch(error => {
  console.error('Seed katalog gagal:', error.code || error.message)
  process.exitCode = 1
}).finally(() => db.end())
