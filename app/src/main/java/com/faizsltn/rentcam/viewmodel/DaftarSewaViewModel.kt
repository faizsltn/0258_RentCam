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
