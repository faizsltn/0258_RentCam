package com.faizsltn.rentcam.data.model

import com.google.gson.annotations.SerializedName

// Respons GET /dashboard (SRS 3.2)
data class Dashboard(
    @SerializedName("ringkasan_status") val ringkasanStatus: Map<String, Int>,
    @SerializedName("total_unit_disewa") val totalUnitDisewa: Int,
    @SerializedName("stok_menipis") val stokMenipis: List<StokMenipis>
)

// Alat dengan stok <= 2 atau habis (REQ-DSB-03)
data class StokMenipis(
    @SerializedName("id_produk") val idProduk: Int,
    @SerializedName("nama_alat") val namaAlat: String,
    val merek: String,
    @SerializedName("nama_kategori") val namaKategori: String,
    val stok: Int,
    val keterangan: String // "MENIPIS" atau "HABIS"
)