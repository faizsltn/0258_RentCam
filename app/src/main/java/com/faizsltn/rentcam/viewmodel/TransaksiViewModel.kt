package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.Transaksi
import com.faizsltn.rentcam.data.repository.TransaksiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransaksiUiState(
    val daftarTransaksi: List<Transaksi> = emptyList(),
    val kataKunci: String = "",
    val statusTerpilih: String? = null,
    val isLoading: Boolean = false,
    val galatMuat: String? = null
)

class TransaksiViewModel(
    private val transaksiRepository: TransaksiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransaksiUiState())
    val uiState: StateFlow<TransaksiUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    init {
        muatTransaksi()
    }

    // REQ-TRX-04 Read (Penyewa: miliknya, Admin: semua) dan REQ-TRX-07 Search
    fun muatTransaksi(jeda: Long = 0) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            _uiState.update { it.copy(isLoading = true, galatMuat = null) }
            val s = _uiState.value
            val hasil = transaksiRepository.getTransaksi(s.kataKunci.trim(), s.statusTerpilih)
            _uiState.update { state ->
                hasil.fold(
                    onSuccess = { state.copy(isLoading = false, daftarTransaksi = it) },
                    onFailure = { state.copy(isLoading = false, galatMuat = it.message) }
                )
            }
        }
    }

    fun ubahKataKunci(nilai: String) {
        _uiState.update { it.copy(kataKunci = nilai) }
        muatTransaksi(jeda = 400)
    }

    // Menekan chip yang sama dua kali = kembali ke "Semua"
    fun pilihStatus(status: String?) {
        _uiState.update {
            it.copy(statusTerpilih = if (it.statusTerpilih == status) null else status)
        }
        muatTransaksi()
    }

    // Dipakai Dashboard (REQ-DSB-04): buka Transaksi langsung dengan filter status
    fun aturStatus(status: String?) {
        if (_uiState.value.statusTerpilih == status) return
        _uiState.update { it.copy(statusTerpilih = status) }
        muatTransaksi()
    }
}