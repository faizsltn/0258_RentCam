package com.faizsltn.rentcam.data.repository

import com.faizsltn.rentcam.data.model.DetailTransaksi
import com.faizsltn.rentcam.data.model.HasilAjukan
import com.faizsltn.rentcam.data.model.StatusRequest
import com.faizsltn.rentcam.data.model.Transaksi
import com.faizsltn.rentcam.data.model.TransaksiRequest
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.panggilApi
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

interface TransaksiRepository {
    suspend fun getTransaksi(kataKunci: String, status: String?): Result<List<Transaksi>>
    suspend fun getDetailTransaksi(id: Int): Result<DetailTransaksi>
    suspend fun ajukanTransaksi(data: TransaksiRequest): Result<HasilAjukan>
    suspend fun uploadBukti(id: Int, file: File): Result<String>
    suspend fun ubahStatus(id: Int, statusBaru: String): Result<String>
    suspend fun batalTransaksi(id: Int): Result<String>
}

class JaringanTransaksiRepository(private val api: ApiService) : TransaksiRepository {

    // REQ-TRX-04 dan REQ-TRX-07
    override suspend fun getTransaksi(kataKunci: String, status: String?): Result<List<Transaksi>> =
        panggilApi { api.getTransaksi(kataKunci.ifBlank { null }, status) }.map { it.data }

    override suspend fun getDetailTransaksi(id: Int): Result<DetailTransaksi> =
        panggilApi { api.getDetailTransaksi(id) }.map { it.data }

    // REQ-TRX-01
    override suspend fun ajukanTransaksi(data: TransaksiRequest): Result<HasilAjukan> =
        panggilApi { api.ajukanTransaksi(data) }.map { it.data }

    // REQ-TRX-03: kirim file dari filesDir sebagai multipart/form-data
    override suspend fun uploadBukti(id: Int, file: File): Result<String> {
        val tipe = if (file.extension == "png") "image/png" else "image/jpeg"
        val part = MultipartBody.Part.createFormData(
            "bukti",
            file.name,
            file.asRequestBody(tipe.toMediaType())
        )
        return panggilApi { api.uploadBukti(id, part) }.map { it.message }
    }

    // REQ-TRX-05 (Admin)
    override suspend fun ubahStatus(id: Int, statusBaru: String): Result<String> =
        panggilApi { api.ubahStatusTransaksi(id, StatusRequest(statusBaru)) }.map { it.message }

    // REQ-TRX-06
    override suspend fun batalTransaksi(id: Int): Result<String> =
        panggilApi { api.batalTransaksi(id) }.map { it.message }
}