package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.UbahUlasanRequest
import com.faizsltn.rentcam.data.model.Ulasan
import com.faizsltn.rentcam.data.repository.SessionManager
import com.faizsltn.rentcam.data.repository.UlasanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Form tambah/ubah ulasan, dipakai di Detail Transaksi dan Detail Alat
data class FormUlasan(
    val idUlasan: Int? = null, // null = tambah, ada isi = ubah
    val idTransaksi: Int = 0,
    val idProduk: Int = 0,
    val namaAlat: String = "",
    val rating: Int = 0,
    val komentar: String = "",
    val errorRating: String? = null,
    val errorKomentar: String? = null,
    val errorUmum: String? = null,
    val isMenyimpan: Boolean = false
)

// REQ-REV-01: rating 1-5 wajib, komentar opsional maksimal 500 karakter
fun FormUlasan.divalidasi(): FormUlasan = copy(
    errorRating = if (rating !in 1..5) "Pilih rating 1 sampai 5 bintang" else null,
    errorKomentar = if (komentar.trim().length > 500) "Komentar maksimal 500 karakter" else null
)

val FormUlasan.valid: Boolean get() = errorRating == null && errorKomentar == null

data class UlasanUiState(
    val daftarUlasan: List<Ulasan> = emptyList(),
    val kataKunci: String = "",
    val ratingTerpilih: Int? = null,
    val idSaya: Int? = null,
    val isLoading: Boolean = false,
    val galat: String? = null,
    val pesan: String? = null,
    val form: FormUlasan? = null,
    val ulasanDihapus: Ulasan? = null,
    val versiData: Int = 0 // naik setiap ulasan berubah, supaya rata-rata rating dimuat ulang
)

class UlasanViewModel(
    savedStateHandle: SavedStateHandle,
    private val ulasanRepository: UlasanRepository,
    sessionManager: SessionManager
) : ViewModel() {

    val idProduk: Int = checkNotNull(savedStateHandle[ARG_ID_PRODUK])

    private val _uiState = MutableStateFlow(UlasanUiState())
    val uiState: StateFlow<UlasanUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    init {
        // Untuk menentukan ulasan mana yang milik pengguna yang sedang login
        viewModelScope.launch {
            sessionManager.idUser.collect { id -> _uiState.update { it.copy(idSaya = id) } }
        }
        muatUlasan()
    }

    // REQ-REV-02 Read dan REQ-REV-05 Search & Filter
    fun muatUlasan(jeda: Long = 0) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            _uiState.update { it.copy(isLoading = true, galat = null) }
            val s = _uiState.value
            val hasil = ulasanRepository.getUlasanProduk(idProduk, s.kataKunci.trim(), s.ratingTerpilih)
            _uiState.update { state ->
                hasil.fold(
                    onSuccess = { state.copy(isLoading = false, daftarUlasan = it) },
                    onFailure = { state.copy(isLoading = false, galat = it.message) }
                )
            }
        }
    }

    fun ubahKataKunci(nilai: String) {
        _uiState.update { it.copy(kataKunci = nilai) }
        muatUlasan(jeda = 400)
    }

    // Menekan chip yang sama dua kali = kembali ke "Semua"
    fun pilihRating(rating: Int?) {
        _uiState.update { it.copy(ratingTerpilih = if (it.ratingTerpilih == rating) null else rating) }
        muatUlasan()
    }

    fun pesanDitampilkan() = _uiState.update { it.copy(pesan = null) }

    // ===== Ubah ulasan milik sendiri (REQ-REV-03) =====
    fun mintaUbah(ulasan: Ulasan, namaAlat: String) = _uiState.update {
        it.copy(
            form = FormUlasan(
                idUlasan = ulasan.idUlasan,
                idProduk = idProduk,
                namaAlat = namaAlat,
                rating = ulasan.rating,
                komentar = ulasan.komentar.orEmpty()
            )
        )
    }

    fun ubahRatingForm(rating: Int) =
        _uiState.update { s -> s.copy(form = s.form?.copy(rating = rating, errorRating = null)) }

    fun ubahKomentarForm(nilai: String) =
        _uiState.update { s -> s.copy(form = s.form?.copy(komentar = nilai, errorKomentar = null)) }

    fun tutupForm() {
        if (_uiState.value.form?.isMenyimpan == true) return
        _uiState.update { it.copy(form = null) }
    }

    fun simpanForm() {
        val awal = _uiState.value.form ?: return
        if (awal.isMenyimpan) return
        val f = awal.divalidasi()
        _uiState.update { it.copy(form = f) }
        val idUlasan = f.idUlasan ?: return
        if (!f.valid) return

        viewModelScope.launch {
            _uiState.update { s -> s.copy(form = s.form?.copy(isMenyimpan = true, errorUmum = null)) }
            ulasanRepository.ubahUlasan(
                idUlasan,
                UbahUlasanRequest(f.rating, f.komentar.trim().ifBlank { null })
            ).fold(
                onSuccess = { pesan ->
                    _uiState.update { it.copy(form = null, pesan = pesan, versiData = it.versiData + 1) }
                    muatUlasan()
                },
                onFailure = { e ->
                    _uiState.update { s -> s.copy(form = s.form?.copy(isMenyimpan = false, errorUmum = e.message)) }
                }
            )
        }
    }

    // ===== Hapus ulasan (REQ-REV-04) =====
    fun mintaHapus(ulasan: Ulasan) = _uiState.update { it.copy(ulasanDihapus = ulasan) }

    fun batalHapus() = _uiState.update { it.copy(ulasanDihapus = null) }

    fun konfirmasiHapus() {
        val ulasan = _uiState.value.ulasanDihapus ?: return
        _uiState.update { it.copy(ulasanDihapus = null) }
        viewModelScope.launch {
            ulasanRepository.hapusUlasan(ulasan.idUlasan).fold(
                onSuccess = { pesan ->
                    _uiState.update { it.copy(pesan = pesan, versiData = it.versiData + 1) }
                    muatUlasan()
                },
                onFailure = { e -> _uiState.update { it.copy(pesan = e.message) } }
            )
        }
    }

    companion object {
        const val ARG_ID_PRODUK = "idProduk"
    }
}