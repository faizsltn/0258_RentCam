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
