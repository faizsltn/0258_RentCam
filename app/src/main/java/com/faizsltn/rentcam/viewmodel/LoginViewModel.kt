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
