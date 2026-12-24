const { test, before, after } = require('node:test')
const assert = require('node:assert/strict')
const { start, stop, api, account, query } = require('./helper')
const { today } = require('../src/catalog-validation')

let admin
let user
const menuBody = extra => ({ name: 'Mie Uji', price: 12000, verified_at: '2026-12-20', category_ids: [], ...extra })

before(async () => {
  await start()
  admin = (await account('Admin Uji', 'admin@example.com', 'admin')).accessToken
  user = (await account('User Uji', 'user@example.com')).accessToken
})
after(stop)

test('REQ-AUTH-008 tanpa sesi 401, User 403, Admin diizinkan di semua rute kelola', async () => {
  const routes = [
    ['POST', '/admin/places'], ['PUT', '/admin/places/1'], ['DELETE', '/admin/places/1'],
    ['GET', '/admin/categories'], ['POST', '/admin/categories'], ['PUT', '/admin/categories/1'],
    ['DELETE', '/admin/categories/1'], ['POST', '/admin/places/1/menus'],
    ['PUT', '/admin/menus/1'], ['DELETE', '/admin/menus/1']
  ]
  for (const [method, url] of routes) {
    assert.equal((await api(method, url)).status, 401, method + ' ' + url)
    assert.equal((await api(method, url, { token: 'palsu' })).status, 401, method + ' ' + url)
    assert.equal((await api(method, url, { token: user })).status, 403, method + ' ' + url)
  }
  assert.equal((await api('GET', '/admin/categories', { token: admin })).status, 200)
  assert.equal((await query('SELECT COUNT(*) AS n FROM menu'))[0].n, 5)
})

test('REQ-AUTH-009 refresh valid memberi token baru, token lama dan palsu ditolak', async () => {
  const session = await account('Sesi Uji', 'sesi@example.com')
  const refreshed = await api('POST', '/auth/refresh', { body: { refreshToken: session.refreshToken } })
  assert.equal(refreshed.status, 200)
  assert.equal((await api('GET', '/auth/me', { token: refreshed.body.accessToken })).status, 200)
  assert.equal((await api('GET', '/auth/me', { token: session.accessToken })).status, 401)
  assert.equal((await api('POST', '/auth/refresh', { body: { refreshToken: session.refreshToken } })).status, 401)
  assert.equal((await api('POST', '/auth/refresh', { body: { refreshToken: 'palsu' } })).status, 401)
})

test('REQ-PLACE-004, 005, 006 tambah, ubah, dan hapus tempat makan', async () => {
  const created = await api('POST', '/admin/places', { token: admin, body: { name: '  Warung   Uji ', address: 'Jalan Uji 1' } })
  assert.equal(created.status, 201)
  assert.equal(created.body.place.name, 'Warung Uji')
  const id = created.body.place.place_id

  const same = { name: 'Warung Uji', address: 'Jalan Uji 1' }
  assert.equal((await api('POST', '/admin/places', { token: admin, body: same })).status, 409)
  // Menyimpan tanpa perubahan tetap berhasil.
  assert.equal((await api('PUT', '/admin/places/' + id, { token: admin, body: same })).status, 200)

  await api('PUT', '/admin/places/' + id, { token: admin, body: { name: 'Warung Uji', address: 'Jalan Baru 2' } })
  assert.equal((await api('GET', '/places/' + id)).body.place.address, 'Jalan Baru 2')

  assert.equal((await api('DELETE', '/admin/places/' + id, { token: admin })).status, 200)
  assert.equal((await api('GET', '/places/' + id)).status, 404)
  assert.equal((await api('GET', '/places')).body.places.length, 2)
})

test('REQ-PLACE-007 isian tempat makan yang tidak valid ditolak', async () => {
  for (const body of [{}, { name: '   ', address: '   ' }, { name: 'A'.repeat(101), address: 'B'.repeat(201) }, { name: 5, address: [] }]) {
    const result = await api('POST', '/admin/places', { token: admin, body })
    assert.equal(result.status, 400)
    assert.ok(result.body.errors.name && result.body.errors.address)
  }
  assert.equal((await api('PUT', '/admin/places/999', { token: admin, body: { name: 'A', address: 'B' } })).status, 404)
  assert.equal((await api('DELETE', '/admin/places/abc', { token: admin })).status, 400)
  assert.equal((await api('GET', '/places')).body.places.length, 2)
})

test('Tempat makan yang masih punya menu tidak bisa dihapus', async () => {
  const result = await api('DELETE', '/admin/places/1', { token: admin })
  assert.equal(result.status, 409)
  assert.match(result.body.message, /2 menu/)
  assert.equal((await api('GET', '/places/1')).body.menus.length, 2)
})

test('REQ-CAT-007, 008, 009 kelola kategori tanpa menghilangkan menu', async () => {
  const created = await api('POST', '/admin/categories', { token: admin, body: { name: 'Asam', type: 'rasa' } })
  assert.equal(created.status, 201)
  const id = created.body.category.category_id
  assert.equal((await api('POST', '/admin/categories', { token: admin, body: { name: 'asam', type: 'rasa' } })).status, 409)
  assert.equal((await api('POST', '/admin/categories', { token: admin, body: { name: 'Asam', type: 'lain' } })).status, 400)
  assert.equal((await api('POST', '/admin/categories', { token: admin, body: { name: ' ', type: 'rasa' } })).status, 400)

  const menu = await api('POST', '/admin/places/1/menus', { token: admin, body: menuBody({ category_ids: [id] }) })
  await api('PUT', '/admin/categories/' + id, { token: admin, body: { name: 'Asam Segar' } })
  assert.equal((await api('GET', '/places/search?taste=' + id)).body.menus[0].name, 'Mie Uji')
  const listed = (await api('GET', '/admin/categories', { token: admin })).body.categories.find(c => c.category_id === id)
  assert.deepEqual([listed.name, listed.menu_count], ['Asam Segar', 1])

  assert.equal((await api('DELETE', '/admin/categories/' + id, { token: admin })).status, 200)
  const left = (await api('GET', '/places/1')).body.menus.find(m => m.menu_id === menu.body.menu_id)
  assert.deepEqual(left.categories, [])
  assert.equal((await query('SELECT COUNT(*) AS n FROM menu_category WHERE category_id = ?', [id]))[0].n, 0)
  await api('DELETE', '/admin/menus/' + menu.body.menu_id, { token: admin })
})

test('REQ-MENU-007, 008, 009, 011, 012 kelola menu, harga, dan tanggal verifikasi', async () => {
  const created = await api('POST', '/admin/places/2/menus', { token: admin, body: menuBody({ category_ids: [1, 5, 5] }) })
  assert.equal(created.status, 201)
  const id = created.body.menu_id
  const find = async () => (await api('GET', '/places/2')).body.menus.find(m => m.menu_id === id)
  assert.deepEqual((await find()).categories.map(c => c.name), ['Pedas', 'Kuah'])

  const changed = menuBody({ name: 'Mie Baru', price: 15000, verified_at: today(), category_ids: [4], photo_url: 'https://example.com/mie.jpg' })
  assert.equal((await api('PUT', '/admin/menus/' + id, { token: admin, body: changed })).status, 200)
  const menu = await find()
  assert.deepEqual(
    [menu.name, menu.price, menu.verified_at, menu.photo_url, menu.categories.map(c => c.name)],
    ['Mie Baru', 15000, today(), 'https://example.com/mie.jpg', ['Goreng']]
  )

  assert.equal((await api('DELETE', '/admin/menus/' + id, { token: admin })).status, 200)
  assert.equal(await find(), undefined)
  assert.equal((await query('SELECT COUNT(*) AS n FROM category'))[0].n, 5)
})

test('REQ-MENU-004, 010 menu tidak valid ditolak dan tidak tersimpan', async () => {
  const wrong = [
    [{ name: '  ' }, 'name'], [{ price: -1 }, 'price'], [{ price: 0 }, 'price'], [{ price: '12000' }, 'price'],
    [{ price: 'abc' }, 'price'], [{ price: 1500.5 }, 'price'], [{ price: 10000001 }, 'price'],
    [{ verified_at: '2026-02-30' }, 'verified_at'], [{ verified_at: '2999-01-01' }, 'verified_at'],
    [{ verified_at: undefined }, 'verified_at'], [{ category_ids: 'x' }, 'category_ids'],
    [{ category_ids: [999] }, 'category_ids'], [{ photo_url: 'http://example.com/a.jpg' }, 'photo_url'],
    [{ photo_url: 'javascript:alert(1)' }, 'photo_url']
  ]
  for (const [extra, field] of wrong) {
    const result = await api('POST', '/admin/places/1/menus', { token: admin, body: menuBody(extra) })
    assert.equal(result.status, 400, JSON.stringify(extra))
    assert.ok(result.body.errors[field], JSON.stringify(extra))
  }
  assert.equal((await api('POST', '/admin/places/999/menus', { token: admin, body: menuBody() })).status, 404)
  assert.equal((await query('SELECT COUNT(*) AS n FROM menu'))[0].n, 5)
})

test('Perubahan menu yang gagal di tengah jalan dibatalkan seluruhnya', async () => {
  const before = (await api('GET', '/places/1')).body
  const result = await api('PUT', '/admin/menus/1', { token: admin, body: menuBody({ name: 'Rusak', category_ids: [999] }) })
  assert.equal(result.status, 400)
  assert.deepEqual((await api('GET', '/places/1')).body, before)
})
