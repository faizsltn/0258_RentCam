package com.faizsltn.rentcam.data.model

import com.google.gson.annotations.SerializedName

// Satu ulasan alat (SRS 3.7)
data class Ulasan(
    @SerializedName("id_ulasan") val idUlasan: Int,
    @SerializedName("id_transaksi") val idTransaksi: Int? = null,
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val rating: Int,
    val komentar: String?,
    @SerializedName("created_at") val createdAt: String?
)