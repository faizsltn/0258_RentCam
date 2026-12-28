package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.UbahUlasanRequest
import com.faizsltn.rentcam.data.model.Ulasan
import com.faizsltn.rentcam.data.repository.SessionManager
import com.faizsltn.rentcam.data.repository.UlasanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Form tambah/ubah ulasan, dipakai di Detail Transaksi dan Detail Alat
data class FormUlasan(
    val idUlasan: Int? = null, // null = tambah, ada isi = ubah
    val idTransaksi: Int = 0,
    val idProduk: Int = 0,
    val namaAlat: String = "",
    val rating: Int = 0,
    val komentar: String = "",
    val errorRating: String? = null,
    val errorKomentar: String? = null,
    val errorUmum: String? = null,
    val isMenyimpan: Boolean = false
)

// REQ-REV-01: rating 1-5 wajib, komentar opsional maksimal 500 karakter
fun FormUlasan.divalidasi(): FormUlasan = copy(
    errorRating = if (rating !in 1..5) "Pilih rating 1 sampai 5 bintang" else null,
    errorKomentar = if (komentar.trim().length > 500) "Komentar maksimal 500 karakter" else null
)
