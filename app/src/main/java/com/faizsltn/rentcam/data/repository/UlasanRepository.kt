package com.faizsltn.rentcam.data.repository

import com.faizsltn.rentcam.data.model.UbahUlasanRequest
import com.faizsltn.rentcam.data.model.Ulasan
import com.faizsltn.rentcam.data.model.UlasanRequest
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.panggilApi

interface UlasanRepository {
    suspend fun getUlasanProduk(idProduk: Int, kataKunci: String, rating: Int?): Result<List<Ulasan>>
    suspend fun tambahUlasan(data: UlasanRequest): Result<String>
    suspend fun ubahUlasan(id: Int, data: UbahUlasanRequest): Result<String>
    suspend fun hapusUlasan(id: Int): Result<String>
}

class JaringanUlasanRepository(private val api: ApiService) : UlasanRepository {

    // REQ-REV-02 dan REQ-REV-05
    override suspend fun getUlasanProduk(idProduk: Int, kataKunci: String, rating: Int?): Result<List<Ulasan>> =
        panggilApi { api.getUlasanProduk(idProduk, kataKunci.ifBlank { null }, rating) }.map { it.data }

    // REQ-REV-01
    override suspend fun tambahUlasan(data: UlasanRequest): Result<String> =
        panggilApi { api.tambahUlasan(data) }.map { it.message }

    // REQ-REV-03
    override suspend fun ubahUlasan(id: Int, data: UbahUlasanRequest): Result<String> =
        panggilApi { api.ubahUlasan(id, data) }.map { it.message }

    // REQ-REV-04
    override suspend fun hapusUlasan(id: Int): Result<String> =
        panggilApi { api.hapusUlasan(id) }.map { it.message }
}