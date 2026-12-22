package com.faizsltn.rentcam.data.remote

import com.faizsltn.rentcam.data.model.MessageResponse
import com.google.gson.Gson
import retrofit2.Response

const val PESAN_TIDAK_TERHUBUNG =
    "Tidak dapat terhubung ke server. Periksa koneksi dan pastikan backend berjalan."

// Mengambil pesan galat {"message": "..."} dari backend (SRS 4.4)
fun Response<*>.pesanGalat(): String {
    val teks = errorBody()?.string()
    val pesan = try {
        Gson().fromJson(teks, MessageResponse::class.java)?.message
    } catch (e: Exception) {
        null
    }
    return pesan ?: "Terjadi kesalahan (kode ${code()})"
}