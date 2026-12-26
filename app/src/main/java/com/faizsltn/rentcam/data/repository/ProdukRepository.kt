package com.faizsltn.rentcam.data.repository

import com.faizsltn.rentcam.data.model.DetailProduk
import com.faizsltn.rentcam.data.model.Produk
import com.faizsltn.rentcam.data.model.ProdukRequest
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.panggilApi

interface ProdukRepository {
    suspend fun getProduk(kataKunci: String, idKategori: Int?): Result<List<Produk>>
    suspend fun getDetailProduk(id: Int): Result<DetailProduk>
    suspend fun tambahProduk(data: ProdukRequest): Result<String>
    suspend fun ubahProduk(id: Int, data: ProdukRequest): Result<String>
    suspend fun hapusProduk(id: Int): Result<String>
}
