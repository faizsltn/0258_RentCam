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

class ProfilViewModel(
    private val penggunaRepository: PenggunaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        muatProfil()
    }

    // REQ-USR-02: melihat profil pribadi
    fun muatProfil() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, galat = null) }
            penggunaRepository.getProfil().fold(
                onSuccess = { p -> _uiState.update { it.copy(isLoading = false, profil = p) } },
                onFailure = { e -> _uiState.update { it.copy(isLoading = false, galat = e.message) } }
            )
        }
    }

    fun mulaiUbah() {
        val p = _uiState.value.profil ?: return
        _uiState.update {
            it.copy(
                isMengubah = true,
                nama = p.namaLengkap,
                telepon = p.noTelepon.orEmpty(),
                alamat = p.alamat.orEmpty(),
                errorNama = null,
                errorTelepon = null,
                errorAlamat = null
            )
        }
    }

    fun batalUbah() = _uiState.update { it.copy(isMengubah = false) }
    fun ubahNama(v: String) = _uiState.update { it.copy(nama = v, errorNama = null) }
    fun ubahTelepon(v: String) =
        _uiState.update { it.copy(telepon = v.filter(Char::isDigit).take(15), errorTelepon = null) }
    fun ubahAlamat(v: String) = _uiState.update { it.copy(alamat = v, errorAlamat = null) }
    fun pesanDitampilkan() = _uiState.update { it.copy(pesan = null) }
