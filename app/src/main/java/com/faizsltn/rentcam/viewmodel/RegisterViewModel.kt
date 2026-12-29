package com.faizsltn.rentcam.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.RegisterRequest
import com.faizsltn.rentcam.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val namaLengkap: String = "",
    val email: String = "",
    val noTelepon: String = "",
    val alamat: String = "",
    val password: String = "",
    val errorNama: String? = null,
    val errorEmail: String? = null,
    val errorTelepon: String? = null,
    val errorAlamat: String? = null,
    val errorPassword: String? = null,
    val isLoading: Boolean = false,
    val pesanGalat: String? = null,
    val pesanBerhasil: String? = null
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun ubahNama(nilai: String) = _uiState.update { it.copy(namaLengkap = nilai, errorNama = null) }
    fun ubahEmail(nilai: String) = _uiState.update { it.copy(email = nilai, errorEmail = null) }
    fun ubahTelepon(nilai: String) = _uiState.update { it.copy(noTelepon = nilai, errorTelepon = null) }
    fun ubahAlamat(nilai: String) = _uiState.update { it.copy(alamat = nilai, errorAlamat = null) }
    fun ubahPassword(nilai: String) = _uiState.update { it.copy(password = nilai, errorPassword = null) }
    fun pesanGalatDitampilkan() = _uiState.update { it.copy(pesanGalat = null) }

    // REQ-AUTH-01: validasi nama, email, telepon 10-15 digit, alamat opsional, password >= 6
    private fun validasiInput(): Boolean {
        val s = _uiState.value
        val errorNama = when {
            s.namaLengkap.isBlank() -> "Nama lengkap wajib diisi"
            s.namaLengkap.trim().length > 100 -> "Nama lengkap maksimal 100 karakter"
            !Regex("^[\\p{L} .']+$").matches(s.namaLengkap.trim()) -> "Nama lengkap hanya boleh berisi huruf" // TAMBAHAN
            else -> null
        }
        val errorEmail = when {
            s.email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches() -> "Format email tidak valid"
            s.email.trim().length > 150 -> "Email maksimal 150 karakter"
            else -> null
        }
        val errorTelepon = if (!Regex("^[0-9]{10,15}$").matches(s.noTelepon.trim())) {
            "Nomor telepon harus 10-15 digit angka"
        } else null
        val errorAlamat = if (s.alamat.trim().length > 255) "Alamat maksimal 255 karakter" else null
        val errorPassword = if (s.password.length < 6) "Password minimal 6 karakter" else null

        _uiState.update {
            it.copy(
                errorNama = errorNama,
                errorEmail = errorEmail,
                errorTelepon = errorTelepon,
                errorAlamat = errorAlamat,
                errorPassword = errorPassword
            )
        }
        return listOf(errorNama, errorEmail, errorTelepon, errorAlamat, errorPassword).all { it == null }
    }

    fun register() {
        if (_uiState.value.isLoading || !validasiInput()) return
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val hasil = try {
                authRepository.register(
                    RegisterRequest(
                        namaLengkap = s.namaLengkap.trim(),
                        email = s.email.trim().lowercase(),
                        password = s.password,
                        noTelepon = s.noTelepon.trim(),
                        alamat = s.alamat.trim().ifBlank { null }
                    )
                )
            } catch (e: Exception) {
                Result.failure(Exception("Terjadi kesalahan, silakan coba lagi"))
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    pesanBerhasil = hasil.getOrNull(),
                    pesanGalat = hasil.exceptionOrNull()?.message
                )
            }
        }
    }
}