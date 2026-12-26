package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.DetailProduk
import com.faizsltn.rentcam.data.repository.ProdukRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailProdukUiState(
    val detail: DetailProduk? = null,
    val isLoading: Boolean = true,
    val galat: String? = null
)

class DetailProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val produkRepository: ProdukRepository
) : ViewModel() {

    val idProduk: Int = checkNotNull(savedStateHandle[ARG_ID_PRODUK])

    private val _uiState = MutableStateFlow(DetailProdukUiState())
    val uiState: StateFlow<DetailProdukUiState> = _uiState.asStateFlow()

    init {
        muatDetail()
    }

    // REQ-PRD-02: detail alat, rata-rata rating, dan daftar ulasan
    fun muatDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, galat = null) }
            val hasil = produkRepository.getDetailProduk(idProduk)
            _uiState.update { s ->
                hasil.fold(
                    onSuccess = { s.copy(isLoading = false, detail = it) },
                    onFailure = { s.copy(isLoading = false, galat = it.message) }
                )
            }
        }
    }

    companion object {
        const val ARG_ID_PRODUK = "idProduk"
    }
}