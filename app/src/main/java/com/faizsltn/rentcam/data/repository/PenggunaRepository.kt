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

class JaringanPenggunaRepository(
    private val api: ApiService,
    private val session: SessionManager
) : PenggunaRepository {

    // REQ-USR-02: profil pribadi
    override suspend fun getProfil(): Result<Pengguna> =
        panggilApi { api.getProfil() }.map { it.data }

    // REQ-USR-03: setelah berhasil, nama di DataStore ikut diperbarui
    override suspend fun ubahProfil(data: ProfilRequest): Result<String> =
        panggilApi { api.ubahProfil(data) }.map { res ->
            session.perbaruiNama(data.namaLengkap)
            res.message
        }
