package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.Dashboard
import com.faizsltn.rentcam.data.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val dashboard: Dashboard? = null,
    val isLoading: Boolean = true,
    val galat: String? = null
)

class DashboardViewModel(
    private val dashboardRepository: DashboardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        muatDashboard()
    }

    // REQ-DSB-01 s.d. REQ-DSB-03: ringkasan status, unit disewa, stok menipis
    fun muatDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, galat = null) }
            dashboardRepository.getDashboard().fold(
                onSuccess = { d -> _uiState.update { it.copy(isLoading = false, dashboard = d) } },
                onFailure = { e -> _uiState.update { it.copy(isLoading = false, galat = e.message) } }
            )
        }
    }
}