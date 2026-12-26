package com.faizsltn.rentcam.data.model

import com.google.gson.annotations.SerializedName

// Status transaksi dan alurnya (SRS Tabel 4)
object StatusTransaksi {
    const val MENUNGGU_PEMBAYARAN = "MENUNGGU_PEMBAYARAN"
    const val MENUNGGU_VERIFIKASI = "MENUNGGU_VERIFIKASI"
    const val SIAP_DIAMBIL = "SIAP_DIAMBIL"
    const val SEDANG_DISEWA = "SEDANG_DISEWA"
    const val SELESAI = "SELESAI"

    val semua = listOf(MENUNGGU_PEMBAYARAN, MENUNGGU_VERIFIKASI, SIAP_DIAMBIL, SEDANG_DISEWA, SELESAI)

    fun label(status: String): String = when (status) {
        MENUNGGU_PEMBAYARAN -> "Menunggu Pembayaran"
        MENUNGGU_VERIFIKASI -> "Menunggu Verifikasi"
        SIAP_DIAMBIL -> "Siap Diambil"
        SEDANG_DISEWA -> "Sedang Disewa"
        SELESAI -> "Selesai"
        else -> status
    }

    // Perubahan status yang boleh dilakukan Admin (REQ-TRX-05)
    fun statusBerikutnya(status: String): List<String> = when (status) {
        MENUNGGU_VERIFIKASI -> listOf(SIAP_DIAMBIL, MENUNGGU_PEMBAYARAN)
        SIAP_DIAMBIL -> listOf(SEDANG_DISEWA)
        SEDANG_DISEWA -> listOf(SELESAI)
        else -> emptyList()
    }

    // Transaksi hanya dapat dibatalkan sebelum Sedang Disewa (REQ-TRX-06)
    fun bisaDibatalkan(status: String): Boolean = status != SEDANG_DISEWA && status != SELESAI
}
