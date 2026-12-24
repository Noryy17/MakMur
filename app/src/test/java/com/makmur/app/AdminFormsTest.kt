package com.makmur.app

import com.makmur.app.ui.format.formatDate
import com.makmur.app.ui.format.formatRupiah
import com.makmur.app.ui.screen.admin.CategoryForm
import com.makmur.app.ui.screen.admin.MenuForm
import com.makmur.app.ui.screen.admin.PlaceForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AdminFormsTest {
    private val today = LocalDate.of(2026, 12, 24)
    private val menu = MenuForm(name = "Soto Ayam", price = "14000", verifiedAt = today)

    @Test
    fun placeNeedsNameAndAddress() {
        assertEquals(setOf("name", "address"), PlaceForm(name = "  ", address = "").errors().keys)
        assertTrue(PlaceForm(name = "Warung 1", address = "Jl. Uji").errors().isEmpty())
    }

    @Test
    fun categoryNameIsRequired() {
        assertEquals(setOf("name"), CategoryForm(name = " ").errors().keys)
        assertTrue(CategoryForm(name = "Asin & Gurih").errors().isEmpty())
    }

    @Test
    fun wrongPricesAreRejected() {
        for (price in listOf("", "abc", "-1", "0", "15.000", "1500,5", "10000001")) {
            assertEquals(price, setOf("price"), menu.copy(price = price).errors(today).keys)
        }
        assertTrue(menu.errors(today).isEmpty())
    }

    @Test
    fun futureDateAndUnsafePhotoAreRejected() {
        assertEquals(setOf("verified_at"), menu.copy(verifiedAt = today.plusDays(1)).errors(today).keys)
        assertEquals(setOf("photo_url"), menu.copy(photoUrl = "http://example.com/a.jpg").errors(today).keys)
    }

    @Test
    fun priceAndDateUseIndonesianFormat() {
        assertEquals("Rp25.000", formatRupiah(25000))
        assertEquals("15 Desember 2026", formatDate("2026-12-15"))
    }
}
