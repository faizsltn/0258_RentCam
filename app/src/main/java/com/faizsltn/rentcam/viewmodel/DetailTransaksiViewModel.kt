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

    // REQ-TRX-04 Read, sekaligus membaca file bukti lokal (REQ-TRX-02)
    fun muatDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, galat = null) }
            transaksiRepository.getDetailTransaksi(idTransaksi).fold(
                onSuccess = { detail ->
                    val file = penyimpananBukti.cariFile(detail.kodeBooking)
                    _uiState.update { it.copy(isLoading = false, detail = detail, fileBukti = file) }
                },
                onFailure = { e -> _uiState.update { it.copy(isLoading = false, galat = e.message) } }
            )
        }
    }

    // REQ-TRX-02 lalu REQ-TRX-03: salin ke filesDir, tampilkan, kemudian kirim ke server
    fun unggahBukti(uri: Uri) {
        val detail = _uiState.value.detail ?: return
        if (_uiState.value.isMemproses) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMemproses = true) }
            penyimpananBukti.simpan(uri, detail.kodeBooking).fold(
                onSuccess = { file ->
                    // Pratinjau dibaca dari file lokal
                    _uiState.update { it.copy(fileBukti = file) }
                    transaksiRepository.uploadBukti(idTransaksi, file).fold(
                        onSuccess = { pesan ->
                            _uiState.update { it.copy(isMemproses = false, pesan = pesan) }
                            muatDetail()
                        },
                        onFailure = { e ->
                            _uiState.update { it.copy(isMemproses = false, pesan = e.message) }
                        }
                    )
                },
                onFailure = { e -> _uiState.update { it.copy(isMemproses = false, pesan = e.message) } }
            )
        }
    }

    // ===== Ubah status oleh Admin (REQ-TRX-05) =====
    fun mintaUbahStatus(statusBaru: String) = _uiState.update { it.copy(statusDikonfirmasi = statusBaru) }

    fun batalUbahStatus() = _uiState.update { it.copy(statusDikonfirmasi = null) }

    fun konfirmasiUbahStatus() {
        val statusBaru = _uiState.value.statusDikonfirmasi ?: return
        _uiState.update { it.copy(statusDikonfirmasi = null, isMemproses = true) }
        viewModelScope.launch {
            transaksiRepository.ubahStatus(idTransaksi, statusBaru).fold(
                onSuccess = { pesan ->
                    _uiState.update { it.copy(isMemproses = false, pesan = pesan) }
                    muatDetail()
                },
                onFailure = { e -> _uiState.update { it.copy(isMemproses = false, pesan = e.message) } }
            )
        }
    }

    // ===== Pembatalan transaksi (REQ-TRX-06) =====
    fun mintaBatal() = _uiState.update { it.copy(konfirmasiBatal = true) }

    fun tutupKonfirmasiBatal() = _uiState.update { it.copy(konfirmasiBatal = false) }

    fun konfirmasiBatal() {
        val detail = _uiState.value.detail ?: return
        _uiState.update { it.copy(konfirmasiBatal = false, isMemproses = true) }
        viewModelScope.launch {
            transaksiRepository.batalTransaksi(idTransaksi).fold(
                onSuccess = { pesan ->
                    penyimpananBukti.hapus(detail.kodeBooking)
                    _uiState.update { it.copy(isMemproses = false, pesan = pesan, dibatalkan = true) }
                },
                onFailure = { e -> _uiState.update { it.copy(isMemproses = false, pesan = e.message) } }
            )
        }
    }

    fun pesanDitampilkan() = _uiState.update { it.copy(pesan = null) }

    companion object {
        const val ARG_ID_TRANSAKSI = "idTransaksi"
    }
}