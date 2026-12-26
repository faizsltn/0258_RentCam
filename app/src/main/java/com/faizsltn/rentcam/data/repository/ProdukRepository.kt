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

class JaringanProdukRepository(private val api: ApiService) : ProdukRepository {

    // REQ-PRD-02 dan REQ-PRD-05
    override suspend fun getProduk(kataKunci: String, idKategori: Int?): Result<List<Produk>> =
        panggilApi { api.getProduk(kataKunci.ifBlank { null }, idKategori) }.map { it.data }

    // REQ-PRD-02: detail beserta rating dan ulasan
    override suspend fun getDetailProduk(id: Int): Result<DetailProduk> =
        panggilApi { api.getDetailProduk(id) }.map { it.data }

    // REQ-PRD-01
    override suspend fun tambahProduk(data: ProdukRequest): Result<String> =
        panggilApi { api.tambahProduk(data) }.map { it.message }

    // REQ-PRD-03
    override suspend fun ubahProduk(id: Int, data: ProdukRequest): Result<String> =
        panggilApi { api.ubahProduk(id, data) }.map { it.message }

    // REQ-PRD-04
    override suspend fun hapusProduk(id: Int): Result<String> =
        panggilApi { api.hapusProduk(id) }.map { it.message }
}