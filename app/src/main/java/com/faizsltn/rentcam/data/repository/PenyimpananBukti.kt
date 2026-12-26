package com.faizsltn.rentcam.data.repository

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Menyalin, membaca, dan menghapus foto bukti transfer di filesDir (REQ-TRX-02)
class PenyimpananBukti(private val context: Context) {

    // Mencari file bukti_<kode_booking> yang sudah tersimpan di perangkat
    suspend fun cariFile(kodeBooking: String): File? = withContext(Dispatchers.IO) {
        EKSTENSI
            .map { File(context.filesDir, "bukti_$kodeBooking.$it") }
            .firstOrNull { it.exists() }
    }

    // Menyalin foto dari Photo Picker ke filesDir dengan nama bukti_<kode_booking>
    suspend fun simpan(uri: Uri, kodeBooking: String): Result<File> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val ekstensi = when (resolver.getType(uri)) {
                "image/jpeg" -> "jpg"
                "image/png" -> "png"
                else -> return@withContext Result.failure(Exception("File harus berformat JPG atau PNG"))
            }
            val ukuran = resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
            if (ukuran > BATAS_UKURAN) {
                return@withContext Result.failure(Exception("Ukuran file maksimal 2 MB"))
            }

            // Bukti lama diganti dengan yang baru
            EKSTENSI.forEach { File(context.filesDir, "bukti_$kodeBooking.$it").delete() }

            val tujuan = File(context.filesDir, "bukti_$kodeBooking.$ekstensi")
            val input = resolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("Foto tidak dapat dibaca"))
            input.use { masuk -> tujuan.outputStream().use { keluar -> masuk.copyTo(keluar) } }

            if (tujuan.length() > BATAS_UKURAN) {
                tujuan.delete()
                return@withContext Result.failure(Exception("Ukuran file maksimal 2 MB"))
            }
            Result.success(tujuan)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan foto bukti transfer"))
        }
    }

    // Dipanggil saat transaksi dibatalkan
    suspend fun hapus(kodeBooking: String) = withContext(Dispatchers.IO) {
        EKSTENSI.forEach { File(context.filesDir, "bukti_$kodeBooking.$it").delete() }
    }

    companion object {
        private val EKSTENSI = listOf("jpg", "png")
        private const val BATAS_UKURAN = 2L * 1024 * 1024 // 2 MB
    }
}