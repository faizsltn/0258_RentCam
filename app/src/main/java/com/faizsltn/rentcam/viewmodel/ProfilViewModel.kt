package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.Pengguna
import com.faizsltn.rentcam.data.model.ProfilRequest
import com.faizsltn.rentcam.data.repository.PenggunaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val profil: Pengguna? = null,
    val isLoading: Boolean = true,
    val galat: String? = null,
    val isMengubah: Boolean = false,
    val nama: String = "",
    val telepon: String = "",
    val alamat: String = "",
    val errorNama: String? = null,
    val errorTelepon: String? = null,
    val errorAlamat: String? = null,
    val isMenyimpan: Boolean = false,
    val pesan: String? = null
)
