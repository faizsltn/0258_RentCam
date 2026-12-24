package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.Kategori
import com.faizsltn.rentcam.data.model.KategoriRequest
import com.faizsltn.rentcam.data.repository.KategoriRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Isi form tambah/ubah kategori (idKategori null = tambah)
data class FormKategori(
    val idKategori: Int? = null,
    val nama: String = "",
    val deskripsi: String = "",
    val errorNama: String? = null,
    val errorDeskripsi: String? = null,
    val errorUmum: String? = null,
    val isMenyimpan: Boolean = false
)

data class KategoriUiState(
    val daftarKategori: List<Kategori> = emptyList(),
    val kataKunci: String = "",
    val isLoading: Boolean = false,
    val galatMuat: String? = null,
    val pesan: String? = null,
    val form: FormKategori? = null,
    val kategoriDihapus: Kategori? = null
)

class KategoriViewModel(private val repository: KategoriRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(KategoriUiState())
    val uiState: StateFlow<KategoriUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    init {
        muatKategori()
    }

    // REQ-KAT-02 Read dan REQ-KAT-05 Search
    fun muatKategori(jeda: Long = 0) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            _uiState.update { it.copy(isLoading = true, galatMuat = null) }
            val hasil = repository.getKategori(_uiState.value.kataKunci.trim())
            _uiState.update { state ->
                hasil.fold(
                    onSuccess = { state.copy(isLoading = false, daftarKategori = it) },
                    onFailure = { state.copy(isLoading = false, galatMuat = it.message) }
                )
            }
        }
    }

    // Pencarian dijalankan 0,4 detik setelah pengguna berhenti mengetik
    fun ubahKataKunci(nilai: String) {
        _uiState.update { it.copy(kataKunci = nilai) }
        muatKategori(jeda = 400)
    }

    fun pesanDitampilkan() = _uiState.update { it.copy(pesan = null) }

    // ===== Form tambah/ubah =====
    fun bukaFormTambah() = _uiState.update { it.copy(form = FormKategori()) }

    fun bukaFormUbah(kategori: Kategori) = _uiState.update {
        it.copy(
            form = FormKategori(
                idKategori = kategori.idKategori,
                nama = kategori.namaKategori,
                deskripsi = kategori.deskripsi
            )
        )
    }

    fun tutupForm() = _uiState.update { it.copy(form = null) }

    fun ubahNamaForm(nilai: String) = _uiState.update {
        it.copy(form = it.form?.copy(nama = nilai, errorNama = null, errorUmum = null))
    }

    fun ubahDeskripsiForm(nilai: String) = _uiState.update {
        it.copy(form = it.form?.copy(deskripsi = nilai, errorDeskripsi = null, errorUmum = null))
    }

    // REQ-KAT-01 Create dan REQ-KAT-03 Update
    fun simpanForm() {
        val form = _uiState.value.form ?: return
        if (form.isMenyimpan) return

        val nama = form.nama.trim()
        val deskripsi = form.deskripsi.trim()
        val errorNama = when {
            nama.isEmpty() -> "Nama kategori wajib diisi"
            nama.length > 50 -> "Nama kategori maksimal 50 karakter"
            else -> null
        }
        val errorDeskripsi = when {
            deskripsi.isEmpty() -> "Deskripsi wajib diisi"
            deskripsi.length > 255 -> "Deskripsi maksimal 255 karakter"
            else -> null
        }
        if (errorNama != null || errorDeskripsi != null) {
            _uiState.update {
                it.copy(form = form.copy(errorNama = errorNama, errorDeskripsi = errorDeskripsi))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(form = form.copy(isMenyimpan = true, errorUmum = null)) }
            val data = KategoriRequest(nama, deskripsi)
            val idKategori = form.idKategori
            val hasil = if (idKategori == null) {
                repository.tambahKategori(data)
            } else {
                repository.ubahKategori(idKategori, data)
            }
            hasil.fold(
                onSuccess = { pesan ->
                    _uiState.update { it.copy(form = null, pesan = pesan) }
                    muatKategori()
                },
                onFailure = { e ->
                    // Misalnya "Nama kategori sudah digunakan" ditampilkan di dalam form
                    _uiState.update {
                        it.copy(form = it.form?.copy(isMenyimpan = false, errorUmum = e.message))
                    }
                }
            )
        }
    }

    // ===== Hapus (REQ-KAT-04) =====
    fun mintaHapus(kategori: Kategori) = _uiState.update { it.copy(kategoriDihapus = kategori) }

    fun batalHapus() = _uiState.update { it.copy(kategoriDihapus = null) }

    fun konfirmasiHapus() {
        val kategori = _uiState.value.kategoriDihapus ?: return
        _uiState.update { it.copy(kategoriDihapus = null) }
        viewModelScope.launch {
            repository.hapusKategori(kategori.idKategori).fold(
                onSuccess = { pesan ->
                    _uiState.update { it.copy(pesan = pesan) }
                    muatKategori()
                },
                onFailure = { e ->
                    // Misalnya "Kategori masih memiliki produk sehingga tidak dapat dihapus"
                    _uiState.update { it.copy(pesan = e.message) }
                }
            )
        }
    }
}