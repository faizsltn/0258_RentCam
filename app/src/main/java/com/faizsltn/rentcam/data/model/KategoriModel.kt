package com.faizsltn.rentcam.data.model

import com.google.gson.annotations.SerializedName

// Data kategori dari GET /kategori (REQ-KAT-02)
data class Kategori(
    @SerializedName("id_kategori") val idKategori: Int,
    @SerializedName("nama_kategori") val namaKategori: String,
    val deskripsi: String,
    @SerializedName("jumlah_produk") val jumlahProduk: Int = 0
)

// Body POST /kategori dan PUT /kategori/:id
data class KategoriRequest(
    @SerializedName("nama_kategori") val namaKategori: String,
    val deskripsi: String
)