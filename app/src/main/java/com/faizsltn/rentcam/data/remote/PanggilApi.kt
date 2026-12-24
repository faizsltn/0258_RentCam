package com.faizsltn.rentcam.data.remote

import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

// Memanggil API lalu mengubah hasilnya menjadi Result (sukses/gagal)
suspend fun <T> panggilApi(aksi: suspend () -> Response<T>): Result<T> = try {
    val res = aksi()
    val body = res.body()
    if (res.isSuccessful && body != null) {
        Result.success(body)
    } else {
        Result.failure(Exception(res.pesanGalat()))
    }
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    Result.failure(Exception(PESAN_TIDAK_TERHUBUNG))
} catch (e: Exception) {
    Result.failure(Exception("Terjadi kesalahan, silakan coba lagi"))
}