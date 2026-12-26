package com.faizsltn.rentcam.ui.components

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val formatIndonesia =
    DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))

// Contoh 2026-12-27 -> "Minggu, 27 Desember 2026"
fun formatTanggal(tanggal: LocalDate): String = tanggal.format(formatIndonesia)

// Dari teks API "YYYY-MM-DD" (dipakai di halaman Transaksi)
fun formatTanggal(teks: String): String = try {
    formatTanggal(LocalDate.parse(teks.take(10)))
} catch (e: Exception) {
    teks
}