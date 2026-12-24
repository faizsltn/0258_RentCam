package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.Kategori
import com.faizsltn.rentcam.data.model.KategoriRequest
import com.faizsltn.rentcam.data.repository.KategoriRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Isi form tambah/ubah kategori (idKategori null = tambah)
data class FormKategori(
    val idKategori: Int? = null,
    val nama: String = "",
    val deskripsi: String = "",
    val errorNama: String? = null,
    val errorDeskripsi: String? = null,
    val errorUmum: String? = null,
    val isMenyimpan: Boolean = false
)

data class KategoriUiState(
    val daftarKategori: List<Kategori> = emptyList(),
    val kataKunci: String = "",
    val isLoading: Boolean = false,
    val galatMuat: String? = null,
    val pesan: String? = null,
    val form: FormKategori? = null,
    val kategoriDihapus: Kategori? = null
)
