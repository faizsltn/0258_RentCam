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
