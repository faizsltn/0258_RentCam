package com.faizsltn.rentcam.data.repository

import com.faizsltn.rentcam.data.model.Kategori
import com.faizsltn.rentcam.data.model.KategoriRequest
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.panggilApi

interface KategoriRepository {
    suspend fun getKategori(kataKunci: String): Result<List<Kategori>>
    suspend fun tambahKategori(data: KategoriRequest): Result<String>
    suspend fun ubahKategori(id: Int, data: KategoriRequest): Result<String>
    suspend fun hapusKategori(id: Int): Result<String>
}

class JaringanKategoriRepository(private val api: ApiService) : KategoriRepository {

    // REQ-KAT-02 dan REQ-KAT-05
    override suspend fun getKategori(kataKunci: String): Result<List<Kategori>> =
        panggilApi { api.getKategori(kataKunci.ifBlank { null }) }.map { it.data }

    // REQ-KAT-01
    override suspend fun tambahKategori(data: KategoriRequest): Result<String> =
        panggilApi { api.tambahKategori(data) }.map { it.message }

    // REQ-KAT-03
    override suspend fun ubahKategori(id: Int, data: KategoriRequest): Result<String> =
        panggilApi { api.ubahKategori(id, data) }.map { it.message }

    // REQ-KAT-04
    override suspend fun hapusKategori(id: Int): Result<String> =
        panggilApi { api.hapusKategori(id) }.map { it.message }
}