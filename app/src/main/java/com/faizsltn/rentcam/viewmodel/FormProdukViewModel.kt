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
