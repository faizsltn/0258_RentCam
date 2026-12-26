package com.faizsltn.rentcam.ui.components

import java.text.NumberFormat
import java.util.Locale

// Format angka ke Rupiah, contoh 150000 -> "Rp150.000"
fun formatRupiah(nilai: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    format.maximumFractionDigits = 0
    return format.format(nilai)
}