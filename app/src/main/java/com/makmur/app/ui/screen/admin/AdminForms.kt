package com.makmur.app.ui.screen.admin

import java.time.LocalDate

// Isi formulir Admin beserta pemeriksaannya. id null berarti data baru.
// Aturannya sama dengan backend/src/catalog-validation.js. Server tetap memeriksa ulang.

data class PlaceForm(val id: Long? = null, val name: String = "", val address: String = "") {
    fun errors(): Map<String, String> = buildMap {
        checkText("name", "Nama tempat makan", name, 100)
        checkText("address", "Alamat", address, 200)
    }
}

data class CategoryForm(val id: Long? = null, val name: String = "", val type: String = "rasa") {
    fun errors(): Map<String, String> = buildMap { checkText("name", "Nama kategori", name, 50) }
}

data class MenuForm(
    val id: Long? = null,
    val name: String = "",
    val price: String = "",
    val verifiedAt: LocalDate = LocalDate.now(),
    val categoryIds: Set<Long> = emptySet(),
    val photoUrl: String = ""
) {
    fun errors(today: LocalDate = LocalDate.now()): Map<String, String> = buildMap {
        checkText("name", "Nama menu", name, 100)
        val amount = price.trim().toLongOrNull()
        when {
            price.isBlank() -> put("price", "Harga wajib diisi.")
            amount == null -> put("price", "Harga harus berupa angka bulat tanpa titik atau huruf.")
            amount < 1 -> put("price", "Harga harus lebih dari 0.")
            amount > 10_000_000 -> put("price", "Harga maksimal Rp10.000.000.")
        }
        if (verifiedAt.isAfter(today)) {
            put("verified_at", "Tanggal verifikasi tidak boleh melewati hari ini.")
        }
        val photo = photoUrl.trim()
        if (photo.isNotEmpty() && (photo.length > 500 || !Regex("https://\\S+", RegexOption.IGNORE_CASE).matches(photo))) {
            put("photo_url", "Tautan foto harus diawali https:// dan maksimal 500 karakter.")
        }
    }
}

private fun MutableMap<String, String>.checkText(key: String, label: String, value: String, max: Int) {
    val text = value.trim()
    when {
        text.isEmpty() -> put(key, "$label wajib diisi.")
        text.codePointCount(0, text.length) > max -> put(key, "$label maksimal $max karakter.")
        text.none { it.isLetterOrDigit() } -> put(key, "$label harus memuat huruf atau angka.")
    }
}
