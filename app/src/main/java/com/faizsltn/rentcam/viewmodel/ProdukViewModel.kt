package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.Kategori
import com.faizsltn.rentcam.data.model.Produk
import com.faizsltn.rentcam.data.repository.KategoriRepository
import com.faizsltn.rentcam.data.repository.ProdukRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProdukUiState(
    val daftarProduk: List<Produk> = emptyList(),
    val daftarKategori: List<Kategori> = emptyList(),
    val kataKunci: String = "",
    val idKategoriTerpilih: Int? = null,
    val isLoading: Boolean = false,
    val galatMuat: String? = null,
    val pesan: String? = null,
    val produkDihapus: Produk? = null
)

class ProdukViewModel(
    private val produkRepository: ProdukRepository,
    private val kategoriRepository: KategoriRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProdukUiState())
    val uiState: StateFlow<ProdukUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    init {
        muatKategori()
        muatProduk()
    }

    // Daftar kategori untuk chip filter, beserta jumlah produknya (REQ-KAT-02)
    fun muatKategori() {
        viewModelScope.launch {
            kategoriRepository.getKategori("").onSuccess { daftar ->
                _uiState.update { it.copy(daftarKategori = daftar) }
            }
        }
    }

    // REQ-PRD-02 Read dan REQ-PRD-05 Search & Filter
    fun muatProduk(jeda: Long = 0) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            _uiState.update { it.copy(isLoading = true, galatMuat = null) }
            val state = _uiState.value
            val hasil = produkRepository.getProduk(state.kataKunci.trim(), state.idKategoriTerpilih)
            _uiState.update { s ->
                hasil.fold(
                    onSuccess = { s.copy(isLoading = false, daftarProduk = it) },
                    onFailure = { s.copy(isLoading = false, galatMuat = it.message) }
                )
            }
        }
    }

    fun ubahKataKunci(nilai: String) {
        _uiState.update { it.copy(kataKunci = nilai) }
        muatProduk(jeda = 400)
    }

    // Menekan chip yang sama dua kali = kembali ke "Semua"
    fun pilihKategori(idKategori: Int?) {
        _uiState.update {
            it.copy(idKategoriTerpilih = if (it.idKategoriTerpilih == idKategori) null else idKategori)
        }
        muatProduk()
    }

    fun pesanDitampilkan() = _uiState.update { it.copy(pesan = null) }

    // ===== Hapus (REQ-PRD-04) =====
    fun mintaHapus(produk: Produk) = _uiState.update { it.copy(produkDihapus = produk) }

    fun batalHapus() = _uiState.update { it.copy(produkDihapus = null) }

    fun konfirmasiHapus() {
        val produk = _uiState.value.produkDihapus ?: return
        _uiState.update { it.copy(produkDihapus = null) }
        viewModelScope.launch {
            produkRepository.hapusProduk(produk.idProduk).fold(
                onSuccess = { pesan ->
                    _uiState.update { it.copy(pesan = pesan) }
                    muatProduk()
                    muatKategori()
                },
                onFailure = { e ->
                    // Misalnya "Produk masih tercatat pada transaksi yang belum selesai"
                    _uiState.update { it.copy(pesan = e.message) }
                }
            )
        }
    }
}