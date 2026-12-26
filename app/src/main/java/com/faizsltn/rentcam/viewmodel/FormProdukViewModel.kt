package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.Kategori
import com.faizsltn.rentcam.data.model.ProdukRequest
import com.faizsltn.rentcam.data.repository.KategoriRepository
import com.faizsltn.rentcam.data.repository.ProdukRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormProdukUiState(
    val idKategori: Int? = null,
    val namaAlat: String = "",
    val merek: String = "",
    val spesifikasi: String = "",
    val kelengkapan: String = "",
    val harga: String = "",
    val stok: String = "",
    val gambarUrl: String = "",
    val errorKategori: String? = null,
    val errorNama: String? = null,
    val errorMerek: String? = null,
    val errorHarga: String? = null,
    val errorStok: String? = null,
    val errorGambar: String? = null,
    val daftarKategori: List<Kategori> = emptyList(),
    val isMemuat: Boolean = false,
    val isMenyimpan: Boolean = false,
    val pesanGalat: String? = null,
    val pesanBerhasil: String? = null
)

class FormProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val produkRepository: ProdukRepository,
    private val kategoriRepository: KategoriRepository
) : ViewModel() {

    // 0 = tambah produk baru, > 0 = ubah produk
    val idProduk: Int = savedStateHandle[ARG_ID_PRODUK] ?: 0
    val isUbah: Boolean get() = idProduk > 0

    private val _uiState = MutableStateFlow(FormProdukUiState())
    val uiState: StateFlow<FormProdukUiState> = _uiState.asStateFlow()

    init {
        muatData()
    }

    private fun muatData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isMemuat = true) }
            kategoriRepository.getKategori("").onSuccess { daftar ->
                _uiState.update { it.copy(daftarKategori = daftar) }
            }
            // Mode ubah: isi form dengan data produk lama
            if (isUbah) {
                produkRepository.getDetailProduk(idProduk).fold(
                    onSuccess = { p ->
                        _uiState.update {
                            it.copy(
                                idKategori = p.idKategori,
                                namaAlat = p.namaAlat,
                                merek = p.merek,
                                spesifikasi = p.spesifikasi.orEmpty(),
                                kelengkapan = p.kelengkapan.orEmpty(),
                                harga = p.hargaPerHari.toString(),
                                stok = p.stok.toString(),
                                gambarUrl = p.gambarUrl.orEmpty()
                            )
                        }
                    },
                    onFailure = { e -> _uiState.update { it.copy(pesanGalat = e.message) } }
                )
            }
            _uiState.update { it.copy(isMemuat = false) }
        }
    }

    fun pilihKategori(id: Int) = _uiState.update { it.copy(idKategori = id, errorKategori = null) }
    fun ubahNama(v: String) = _uiState.update { it.copy(namaAlat = v, errorNama = null) }
    fun ubahMerek(v: String) = _uiState.update { it.copy(merek = v, errorMerek = null) }
    fun ubahSpesifikasi(v: String) = _uiState.update { it.copy(spesifikasi = v) }
    fun ubahKelengkapan(v: String) = _uiState.update { it.copy(kelengkapan = v) }
    fun ubahHarga(v: String) = _uiState.update { it.copy(harga = v.filter(Char::isDigit), errorHarga = null) }
    fun ubahStok(v: String) = _uiState.update { it.copy(stok = v.filter(Char::isDigit), errorStok = null) }
    fun ubahGambar(v: String) = _uiState.update { it.copy(gambarUrl = v, errorGambar = null) }
    fun pesanGalatDitampilkan() = _uiState.update { it.copy(pesanGalat = null) }

    // REQ-PRD-01: kategori, nama, merek wajib; harga > 0; stok >= 0; URL gambar opsional
    private fun validasiInput(): Boolean {
        val s = _uiState.value
        val harga = s.harga.toIntOrNull()
        val stok = s.stok.toIntOrNull()
        val errorKategori = if (s.idKategori == null) "Kategori wajib dipilih" else null
        val errorNama = when {
            s.namaAlat.isBlank() -> "Nama alat wajib diisi"
            s.namaAlat.trim().length > 100 -> "Nama alat maksimal 100 karakter"
            else -> null
        }
        val errorMerek = when {
            s.merek.isBlank() -> "Merek wajib diisi"
            s.merek.trim().length > 50 -> "Merek maksimal 50 karakter"
            else -> null
        }
        val errorHarga = if (harga == null || harga <= 0) {
            "Harga sewa per hari harus bilangan bulat lebih dari 0"
        } else null
        val errorStok = if (stok == null || stok < 0) "Stok harus bilangan bulat minimal 0" else null
        val errorGambar = if (s.gambarUrl.trim().length > 255) "URL gambar maksimal 255 karakter" else null

        _uiState.update {
            it.copy(
                errorKategori = errorKategori,
                errorNama = errorNama,
                errorMerek = errorMerek,
                errorHarga = errorHarga,
                errorStok = errorStok,
                errorGambar = errorGambar
            )
        }
        return listOf(errorKategori, errorNama, errorMerek, errorHarga, errorStok, errorGambar)
            .all { it == null }
    }

    // REQ-PRD-01 Create dan REQ-PRD-03 Update
    fun simpan() {
        if (_uiState.value.isMenyimpan || !validasiInput()) return
        val s = _uiState.value
        val data = ProdukRequest(
            idKategori = s.idKategori ?: return,
            namaAlat = s.namaAlat.trim(),
            merek = s.merek.trim(),
            spesifikasi = s.spesifikasi.trim().ifBlank { null },
            kelengkapan = s.kelengkapan.trim().ifBlank { null },
            hargaPerHari = s.harga.toInt(),
            stok = s.stok.toInt(),
            gambarUrl = s.gambarUrl.trim().ifBlank { null }
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isMenyimpan = true) }
            val hasil = if (isUbah) {
                produkRepository.ubahProduk(idProduk, data)
            } else {
                produkRepository.tambahProduk(data)
            }
            _uiState.update {
                it.copy(
                    isMenyimpan = false,
                    pesanBerhasil = hasil.getOrNull(),
                    pesanGalat = hasil.exceptionOrNull()?.message
                )
            }
        }
    }

    companion object {
        const val ARG_ID_PRODUK = "idProduk"
    }
}