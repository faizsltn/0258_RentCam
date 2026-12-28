package com.faizsltn.rentcam.data.repository

import com.faizsltn.rentcam.data.model.Pengguna
import com.faizsltn.rentcam.data.model.ProfilRequest
import com.faizsltn.rentcam.data.model.StatusAkunRequest
import com.faizsltn.rentcam.data.model.TambahPenggunaRequest
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.panggilApi

interface PenggunaRepository {
    suspend fun getProfil(): Result<Pengguna>
    suspend fun ubahProfil(data: ProfilRequest): Result<String>
    suspend fun getPengguna(kataKunci: String): Result<List<Pengguna>>
    suspend fun tambahPengguna(data: TambahPenggunaRequest): Result<String>
    suspend fun ubahStatusAkun(id: Int, status: String): Result<String>
    suspend fun hapusPengguna(id: Int): Result<String>
}
