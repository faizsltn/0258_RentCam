package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faizsltn.rentcam.data.model.DetailProduk
import com.faizsltn.rentcam.data.model.HasilAjukan
import com.faizsltn.rentcam.data.model.ItemSewaRequest
import com.faizsltn.rentcam.data.model.MetodePembayaran
import com.faizsltn.rentcam.data.model.TransaksiRequest
import com.faizsltn.rentcam.data.repository.TransaksiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

// Satu alat di Daftar Sewa (keranjang sementara, SRS Glosarium)
data class ItemDaftarSewa(
    val idProduk: Int,
    val namaAlat: String,
    val namaKategori: String,
    val hargaPerHari: Int,
    val stok: Int,
    val gambarUrl: String?,
    val jumlah: Int
)

data class DaftarSewaUiState(
    val daftarItem: List<ItemDaftarSewa> = emptyList(),
    val tanggalMulai: LocalDate? = null,
    val durasi: String = "1",
    val metode: String = MetodePembayaran.TRANSFER,
    val errorTanggal: String? = null,
    val errorDurasi: String? = null,
    val isMengajukan: Boolean = false,
    val pesanGalat: String? = null,
    val hasil: HasilAjukan? = null
) {
    val durasiHari: Int get() = durasi.toIntOrNull() ?: 0
    val jumlahUnit: Int get() = daftarItem.sumOf { it.jumlah }

    // Total = Σ (harga per hari × jumlah unit) × durasi (SRS Bab 6)
    val totalBiaya: Int get() = daftarItem.sumOf { it.hargaPerHari * it.jumlah } * durasiHari
}

class DaftarSewaViewModel(
    private val transaksiRepository: TransaksiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DaftarSewaUiState())
    val uiState: StateFlow<DaftarSewaUiState> = _uiState.asStateFlow()

    // Dipanggil dari Detail Alat; hasilnya pesan untuk Snackbar
    fun tambahAlat(produk: DetailProduk): String {
        if (produk.stok <= 0) return "Stok ${produk.namaAlat} sedang habis"
        val lama = _uiState.value.daftarItem.find { it.idProduk == produk.idProduk }
        if (lama != null && lama.jumlah >= produk.stok) {
            return "Jumlah ${produk.namaAlat} di Daftar Sewa sudah sama dengan stok"
        }
        val baru = ItemDaftarSewa(
            idProduk = produk.idProduk,
            namaAlat = produk.namaAlat,
            namaKategori = produk.namaKategori,
            hargaPerHari = produk.hargaPerHari,
            stok = produk.stok,
            gambarUrl = produk.gambarUrl,
            jumlah = (lama?.jumlah ?: 0) + 1
        )
        _uiState.update { s ->
            s.copy(
                daftarItem = if (lama == null) {
                    s.daftarItem + baru
                } else {
                    s.daftarItem.map { if (it.idProduk == produk.idProduk) baru else it }
                }
            )
        }
        return "${produk.namaAlat} ditambahkan ke Daftar Sewa"
    }

    // REQ-TRX-01: jumlah unit minimal 1 dan maksimal stok
    fun ubahJumlah(idProduk: Int, jumlah: Int) = _uiState.update { s ->
        s.copy(daftarItem = s.daftarItem.map {
            if (it.idProduk == idProduk) it.copy(jumlah = jumlah.coerceIn(1, it.stok)) else it
        })
    }

    fun hapusAlat(idProduk: Int) = _uiState.update { s ->
        s.copy(daftarItem = s.daftarItem.filterNot { it.idProduk == idProduk })
    }

    // DatePicker Material 3 mengirim waktu dalam milidetik UTC
    fun pilihTanggal(millis: Long) {
        val tanggal = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
        _uiState.update { it.copy(tanggalMulai = tanggal, errorTanggal = null) }
    }

    fun ubahDurasi(nilai: String) =
        _uiState.update { it.copy(durasi = nilai.filter(Char::isDigit).take(3), errorDurasi = null) }

    fun pilihMetode(metode: String) = _uiState.update { it.copy(metode = metode) }

    fun pesanGalatDitampilkan() = _uiState.update { it.copy(pesanGalat = null) }

    fun hasilDitampilkan() = _uiState.update { it.copy(hasil = null) }

    // Dipanggil saat logout supaya Daftar Sewa tidak terbawa ke akun lain
    fun kosongkan() {
        _uiState.value = DaftarSewaUiState()
    }

    // REQ-TRX-01: tanggal mulai >= hari ini, durasi >= 1 hari
    private fun validasi(): Boolean {
        val s = _uiState.value
        val errorTanggal = when {
            s.tanggalMulai == null -> "Tanggal mulai wajib dipilih"
            s.tanggalMulai.isBefore(LocalDate.now()) -> "Tanggal mulai tidak boleh sebelum hari ini"
            else -> null
        }
        val errorDurasi = if (s.durasiHari < 1) "Durasi sewa minimal 1 hari" else null
        _uiState.update { it.copy(errorTanggal = errorTanggal, errorDurasi = errorDurasi) }
        return errorTanggal == null && errorDurasi == null
    }

    // REQ-TRX-01 Create: kirim Daftar Sewa sebagai satu transaksi
    fun ajukan() {
        val s = _uiState.value
        if (s.isMengajukan) return
        if (s.daftarItem.isEmpty()) {
            _uiState.update { it.copy(pesanGalat = "Daftar sewa masih kosong") }
            return
        }
        if (!validasi()) return
        val tanggal = s.tanggalMulai ?: return

        val data = TransaksiRequest(
            tanggalMulai = tanggal.toString(), // format YYYY-MM-DD
            durasiHari = s.durasiHari,
            metodePembayaran = s.metode,
            items = s.daftarItem.map { ItemSewaRequest(it.idProduk, it.jumlah) }
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isMengajukan = true) }
            transaksiRepository.ajukanTransaksi(data).fold(
                // Berhasil: Daftar Sewa dikosongkan, kode booking ditampilkan
                onSuccess = { hasil -> _uiState.value = DaftarSewaUiState(hasil = hasil) },
                onFailure = { e ->
                    _uiState.update { it.copy(isMengajukan = false, pesanGalat = e.message) }
                }
            )
        }
    }
}