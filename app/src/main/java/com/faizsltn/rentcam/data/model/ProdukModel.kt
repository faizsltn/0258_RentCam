package com.faizsltn.rentcam.data.model

import com.google.gson.annotations.SerializedName

// Kartu katalog dari GET /produk (REQ-PRD-02)
data class Produk(
    @SerializedName("id_produk") val idProduk: Int,
    @SerializedName("id_kategori") val idKategori: Int,
    @SerializedName("nama_kategori") val namaKategori: String,
    @SerializedName("nama_alat") val namaAlat: String,
    val merek: String,
    @SerializedName("harga_per_hari") val hargaPerHari: Int,
    val stok: Int,
    @SerializedName("gambar_url") val gambarUrl: String?
)

// Detail alat dari GET /produk/:id beserta rating dan ulasan (REQ-PRD-02)
data class DetailProduk(
    @SerializedName("id_produk") val idProduk: Int,
    @SerializedName("id_kategori") val idKategori: Int,
    @SerializedName("nama_kategori") val namaKategori: String,
    @SerializedName("nama_alat") val namaAlat: String,
    val merek: String,
    val spesifikasi: String?,
    val kelengkapan: String?,
    @SerializedName("harga_per_hari") val hargaPerHari: Int,
    val stok: Int,
    @SerializedName("gambar_url") val gambarUrl: String?,
    @SerializedName("rata_rata_rating") val rataRataRating: Double,
    @SerializedName("jumlah_ulasan") val jumlahUlasan: Int,
    val ulasan: List<Ulasan>
)

// Body POST /produk dan PUT /produk/:id (REQ-PRD-01, REQ-PRD-03)
data class ProdukRequest(
    @SerializedName("id_kategori") val idKategori: Int,
    @SerializedName("nama_alat") val namaAlat: String,
    val merek: String,
    val spesifikasi: String?,
    val kelengkapan: String?,
    @SerializedName("harga_per_hari") val hargaPerHari: Int,
    val stok: Int,
    @SerializedName("gambar_url") val gambarUrl: String?
)