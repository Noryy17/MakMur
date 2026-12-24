const { test, before, after } = require('node:test')
const assert = require('node:assert/strict')
const { start, stop, api } = require('./helper')

before(start)
after(stop)

const names = async url => (await api('GET', '/places/search' + url)).body.menus.map(m => m.name)

test('REQ-PLACE-003 dan REQ-MENU-005 cari warung dan menu', async () => {
  assert.deepEqual(await names('?q=bakso'), ['Bakso Kuah'])
  const result = await api('GET', '/places/search?q=Kedai%20Kuah')
  assert.deepEqual(result.body.places.map(p => p.name), ['Demo Kedai Kuah Kampus'])
})

test('REQ-CAT-003, 006, 010 filter digabung dan batas harga inklusif', async () => {
  assert.deepEqual(await names('?taste=3&serving=5&maxPrice=15000'), ['Soto Ayam'])
  assert.deepEqual(await names('?serving=5&maxPrice=25000'), ['Soto Ayam', 'Bakso Kuah'])
  assert.deepEqual(await names('?taste=1&serving=5'), [])
  assert.equal((await names('')).length, 5)
})

test('Filter tidak valid ditolak', async () => {
  for (const url of ['?maxPrice=20000', '?taste=abc', '?taste=5', '?q=' + 'a'.repeat(101)]) {
    assert.equal((await api('GET', '/places/search' + url)).status, 400, url)
  }
})
