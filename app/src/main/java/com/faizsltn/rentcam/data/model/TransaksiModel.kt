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

object MetodePembayaran {
    const val TRANSFER = "TRANSFER"
    const val BAYAR_DI_TEMPAT = "BAYAR_DI_TEMPAT"

    fun label(metode: String): String = if (metode == TRANSFER) "Transfer" else "Bayar di Tempat"
}

// Item riwayat dari GET /transaksi (REQ-TRX-04)
data class Transaksi(
    @SerializedName("id_transaksi") val idTransaksi: Int,
    @SerializedName("kode_booking") val kodeBooking: String,
    @SerializedName("nama_penyewa") val namaPenyewa: String,
    @SerializedName("tanggal_mulai") val tanggalMulai: String,
    @SerializedName("durasi_hari") val durasiHari: Int,
    @SerializedName("total_harga") val totalHarga: Int,
    @SerializedName("metode_pembayaran") val metodePembayaran: String,
    @SerializedName("status_transaksi") val statusTransaksi: String,
    @SerializedName("daftar_alat") val daftarAlat: String?
)

// Satu baris detail_sewa
data class DetailSewa(
    @SerializedName("id_detail") val idDetail: Int,
    @SerializedName("id_produk") val idProduk: Int?,
    @SerializedName("nama_alat") val namaAlat: String,
    @SerializedName("jumlah_unit") val jumlahUnit: Int,
    @SerializedName("harga_per_hari") val hargaPerHari: Int,
    val subtotal: Int
)

// Detail dari GET /transaksi/:id (REQ-TRX-04)
data class DetailTransaksi(
    @SerializedName("id_transaksi") val idTransaksi: Int,
    @SerializedName("kode_booking") val kodeBooking: String,
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("nama_penyewa") val namaPenyewa: String,
    @SerializedName("email_penyewa") val emailPenyewa: String?,
    @SerializedName("telepon_penyewa") val teleponPenyewa: String?,
    @SerializedName("alamat_penyewa") val alamatPenyewa: String?,
    @SerializedName("tanggal_mulai") val tanggalMulai: String,
    @SerializedName("durasi_hari") val durasiHari: Int,
    @SerializedName("total_harga") val totalHarga: Int,
    @SerializedName("metode_pembayaran") val metodePembayaran: String,
    @SerializedName("status_transaksi") val statusTransaksi: String,
    @SerializedName("bukti_bayar_url") val buktiBayarUrl: String?,
    @SerializedName("created_at") val createdAt: String?,
    val detail: List<DetailSewa>
)

// Body POST /transaksi (REQ-TRX-01)
data class ItemSewaRequest(
    @SerializedName("id_produk") val idProduk: Int,
    @SerializedName("jumlah_unit") val jumlahUnit: Int
)

data class TransaksiRequest(
    @SerializedName("tanggal_mulai") val tanggalMulai: String,
    @SerializedName("durasi_hari") val durasiHari: Int,
    @SerializedName("metode_pembayaran") val metodePembayaran: String,
    val items: List<ItemSewaRequest>
)

// Respons POST /transaksi: kode booking dan status awal
data class HasilAjukan(
    @SerializedName("id_transaksi") val idTransaksi: Int,
    @SerializedName("kode_booking") val kodeBooking: String,
    @SerializedName("status_transaksi") val statusTransaksi: String,
    @SerializedName("total_harga") val totalHarga: Int
)

data class AjukanTransaksiResponse(
    val message: String,
    val data: HasilAjukan
)

// Body PUT /transaksi/:id/status (REQ-TRX-05)
data class StatusRequest(
    @SerializedName("status_transaksi") val statusTransaksi: String
)