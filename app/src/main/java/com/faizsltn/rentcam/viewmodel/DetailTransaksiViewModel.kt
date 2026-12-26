package com.faizsltn.rentcam.viewmodel

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.DetailTransaksi
import com.faizsltn.rentcam.data.repository.PenyimpananBukti
import com.faizsltn.rentcam.data.repository.TransaksiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class DetailTransaksiUiState(
    val detail: DetailTransaksi? = null,
    val fileBukti: File? = null,
    val isLoading: Boolean = true,
    val galat: String? = null,
    val isMemproses: Boolean = false,
    val pesan: String? = null,
    val statusDikonfirmasi: String? = null,
    val konfirmasiBatal: Boolean = false,
    val dibatalkan: Boolean = false
)

class DetailTransaksiViewModel(
    savedStateHandle: SavedStateHandle,
    private val transaksiRepository: TransaksiRepository,
    private val penyimpananBukti: PenyimpananBukti
) : ViewModel() {

    val idTransaksi: Int = checkNotNull(savedStateHandle[ARG_ID_TRANSAKSI])

    private val _uiState = MutableStateFlow(DetailTransaksiUiState())
    val uiState: StateFlow<DetailTransaksiUiState> = _uiState.asStateFlow()

    init {
        muatDetail()
    }
