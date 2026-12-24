package com.makmur.app.ui.format

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val indonesia = Locale.forLanguageTag("id-ID")
private val dateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", indonesia)

// 25000 menjadi Rp25.000
fun formatRupiah(price: Long): String = "Rp" + NumberFormat.getIntegerInstance(indonesia).format(price)

fun formatDate(date: LocalDate): String = date.format(dateFormat)

// 2026-12-15 menjadi 15 Desember 2026
fun formatDate(text: String): String = try {
    formatDate(LocalDate.parse(text))
} catch (_: DateTimeParseException) {
    text
}
