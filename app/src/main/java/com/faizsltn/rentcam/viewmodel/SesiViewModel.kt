package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.repository.AuthRepository
import com.faizsltn.rentcam.data.repository.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StatusSesi {
    object Memuat : StatusSesi
    object BelumLogin : StatusSesi
    data class SudahLogin(val role: String, val namaLengkap: String) : StatusSesi
}

class SesiViewModel(
    sessionManager: SessionManager,
    private val authRepository: AuthRepository
) : ViewModel() {

    // Cek token/role tersimpan saat aplikasi dibuka (SRS 3.1.2 Login)
    val statusSesi: StateFlow<StatusSesi> =
        combine(sessionManager.role, sessionManager.namaLengkap) { role, nama ->
            if (role.isNullOrBlank()) StatusSesi.BelumLogin
            else StatusSesi.SudahLogin(role, nama.orEmpty())
        }.stateIn(viewModelScope, SharingStarted.Eagerly, StatusSesi.Memuat)

    // REQ-AUTH-06: logout
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}