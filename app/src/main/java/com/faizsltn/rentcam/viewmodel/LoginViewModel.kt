package com.faizsltn.rentcam.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val isLoading: Boolean = false,
    val pesanGalat: String? = null
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun ubahEmail(nilai: String) {
        _uiState.update { it.copy(email = nilai, errorEmail = null) }
    }

    fun ubahPassword(nilai: String) {
        _uiState.update { it.copy(password = nilai, errorPassword = null) }
    }

    fun pesanGalatDitampilkan() {
        _uiState.update { it.copy(pesanGalat = null) }
    }

    // Validasi inline sebelum memanggil API
    private fun validasiInput(): Boolean {
        val state = _uiState.value
        val errorEmail = when {
            state.email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches() -> "Format email tidak valid"
            else -> null
        }
        val errorPassword = if (state.password.isBlank()) "Password wajib diisi" else null
        _uiState.update { it.copy(errorEmail = errorEmail, errorPassword = errorPassword) }
        return errorEmail == null && errorPassword == null
    }

    // REQ-AUTH-02: login, pesan galat tampil jika gagal
    fun login() {
        if (_uiState.value.isLoading || !validasiInput()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val hasil = try {
                authRepository.login(_uiState.value.email, _uiState.value.password)
            } catch (e: Exception) {
                Result.failure(Exception("Terjadi kesalahan, silakan coba lagi"))
            }
            // Jika berhasil, SesiViewModel otomatis membuka halaman sesuai role
            _uiState.update {
                it.copy(isLoading = false, pesanGalat = hasil.exceptionOrNull()?.message)
            }
        }
    }
}