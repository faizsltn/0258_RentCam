package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.Pengguna
import com.faizsltn.rentcam.data.model.TambahPenggunaRequest
import com.faizsltn.rentcam.data.repository.PenggunaRepository
import com.faizsltn.rentcam.data.repository.SessionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Form tambah akun oleh Admin (REQ-USR-01)
data class FormPengguna(
    val nama: String = "",
    val email: String = "",
    val telepon: String = "",
    val alamat: String = "",
    val password: String = "",
    val role: String = "PENYEWA",
    val errorNama: String? = null,
    val errorEmail: String? = null,
    val errorTelepon: String? = null,
    val errorAlamat: String? = null,
    val errorPassword: String? = null,
    val errorUmum: String? = null,
    val isMenyimpan: Boolean = false
)

data class PenggunaUiState(
    val daftarPengguna: List<Pengguna> = emptyList(),
    val kataKunci: String = "",
    val idSaya: Int? = null,
    val isLoading: Boolean = false,
    val galatMuat: String? = null,
    val pesan: String? = null,
    val form: FormPengguna? = null,
    val penggunaUbahStatus: Pengguna? = null,
    val penggunaDihapus: Pengguna? = null
)

class PenggunaViewModel(
    private val penggunaRepository: PenggunaRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PenggunaUiState())
    val uiState: StateFlow<PenggunaUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    init {
        // id Admin yang sedang login, supaya akunnya sendiri tidak bisa dinonaktifkan/dihapus
        viewModelScope.launch {
            sessionManager.idUser.collect { id -> _uiState.update { it.copy(idSaya = id) } }
        }
        muatPengguna()
    }

    // REQ-USR-02 Read dan REQ-USR-05 Search
    fun muatPengguna(jeda: Long = 0) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            _uiState.update { it.copy(isLoading = true, galatMuat = null) }
            val hasil = penggunaRepository.getPengguna(_uiState.value.kataKunci.trim())
            _uiState.update { s ->
                hasil.fold(
                    onSuccess = { s.copy(isLoading = false, daftarPengguna = it) },
                    onFailure = { s.copy(isLoading = false, galatMuat = it.message) }
                )
            }
        }
    }

    fun ubahKataKunci(nilai: String) {
        _uiState.update { it.copy(kataKunci = nilai) }
        muatPengguna(jeda = 400)
    }

    fun pesanDitampilkan() = _uiState.update { it.copy(pesan = null) }

    // ===== Tambah akun (REQ-USR-01) =====
    fun bukaFormTambah() = _uiState.update { it.copy(form = FormPengguna()) }

    fun tutupForm() {
        if (_uiState.value.form?.isMenyimpan == true) return
        _uiState.update { it.copy(form = null) }
    }

    private fun ubahForm(aksi: (FormPengguna) -> FormPengguna) =
        _uiState.update { s -> s.copy(form = s.form?.let(aksi)) }

    fun ubahNamaForm(v: String) = ubahForm { it.copy(nama = v, errorNama = null) }
    fun ubahEmailForm(v: String) = ubahForm { it.copy(email = v, errorEmail = null, errorUmum = null) }
    fun ubahTeleponForm(v: String) =
        ubahForm { it.copy(telepon = v.filter(Char::isDigit).take(15), errorTelepon = null) }
    fun ubahAlamatForm(v: String) = ubahForm { it.copy(alamat = v, errorAlamat = null) }
    fun ubahPasswordForm(v: String) = ubahForm { it.copy(password = v, errorPassword = null) }
    fun pilihRoleForm(role: String) = ubahForm { it.copy(role = role) }
