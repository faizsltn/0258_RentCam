package com.faizsltn.rentcam.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.data.model.DetailProduk
import com.faizsltn.rentcam.data.model.Ulasan
import com.faizsltn.rentcam.ui.components.BarisBintang
import com.faizsltn.rentcam.ui.components.DialogKonfirmasi
import com.faizsltn.rentcam.ui.components.DialogUlasan
import com.faizsltn.rentcam.ui.components.GambarAlat
import com.faizsltn.rentcam.ui.components.PesanKosong
import com.faizsltn.rentcam.ui.components.formatRupiah
import com.faizsltn.rentcam.ui.components.formatTanggal
import com.faizsltn.rentcam.viewmodel.DetailProdukViewModel
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel
import com.faizsltn.rentcam.viewmodel.UlasanUiState
import com.faizsltn.rentcam.viewmodel.UlasanViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailAlat(
    isAdmin: Boolean,
    onKembali: () -> Unit,
    onUbah: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onTambahKeDaftarSewa: ((DetailProduk) -> String)? = null,
    viewModel: DetailProdukViewModel = viewModel(factory = PenyediaViewModel.Factory),
    ulasanViewModel: UlasanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ulasanState by ulasanViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Muat ulang setelah kembali dari Form Produk (data bisa berubah)
    LifecycleResumeEffect(Unit) {
        viewModel.muatDetail()
        ulasanViewModel.muatUlasan()
        onPauseOrDispose { }
    }

    // Setelah ulasan diubah/dihapus, rata-rata rating ikut dimuat ulang
    LaunchedEffect(ulasanState.versiData) {
        if (ulasanState.versiData > 0) viewModel.muatDetail()
    }

    LaunchedEffect(ulasanState.pesan) {
        ulasanState.pesan?.let {
            snackbarHostState.showSnackbar(it)
            ulasanViewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Alat") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    // REQ-PRD-03: Admin bisa langsung mengubah produk dari detail
                    if (isAdmin && uiState.detail != null) {
                        IconButton(onClick = { onUbah(viewModel.idProduk) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Ubah produk")
                        }
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        bottomBar = {
            // REQ-TRX-01: Penyewa menambahkan alat ke Daftar Sewa
            val detail = uiState.detail
            if (onTambahKeDaftarSewa != null && detail != null) {
                Surface(shadowElevation = 8.dp) {
                    Button(
                        onClick = {
                            val pesan = onTambahKeDaftarSewa(detail)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(pesan)
                            }
                        },
                        enabled = detail.stok > 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(52.dp)
                    ) {
                        Icon(Icons.Filled.AddShoppingCart, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (detail.stok > 0) "Tambah ke Daftar Sewa" else "Stok habis")
                    }
                }
            }
        }
    ) { innerPadding ->
        val detail = uiState.detail
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && detail == null -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )

                detail == null -> PesanKosong(
                    pesan = uiState.galat ?: "Produk tidak ditemukan",
                    teksTombol = "Coba lagi",
                    onTombol = viewModel::muatDetail
                )

                else -> IsiDetail(
                    detail = detail,
                    ulasanState = ulasanState,
                    isAdmin = isAdmin,
                    onKataKunci = ulasanViewModel::ubahKataKunci,
                    onRating = ulasanViewModel::pilihRating,
                    onUbahUlasan = { ulasan -> ulasanViewModel.mintaUbah(ulasan, detail.namaAlat) },
                    onHapusUlasan = ulasanViewModel::mintaHapus
                )
            }
        }
    }

    // REQ-REV-03: ubah ulasan milik sendiri
    ulasanState.form?.let { form ->
        DialogUlasan(
            form = form,
            onRating = ulasanViewModel::ubahRatingForm,
            onKomentar = ulasanViewModel::ubahKomentarForm,
            onSimpan = ulasanViewModel::simpanForm,
            onBatal = ulasanViewModel::tutupForm
        )
    }

    // REQ-REV-04: konfirmasi hapus ulasan
    ulasanState.ulasanDihapus?.let { ulasan ->
        DialogKonfirmasi(
            judul = "Hapus ulasan",
            pesan = "Hapus ulasan dari ${ulasan.namaLengkap}? Tindakan ini tidak dapat dibatalkan.",
            teksKonfirmasi = "Hapus",
            onKonfirmasi = ulasanViewModel::konfirmasiHapus,
            onBatal = ulasanViewModel::batalHapus
        )
    }
}

// REQ-PRD-02 dan REQ-REV-02: spesifikasi, kelengkapan, rata-rata rating, dan daftar ulasan
@Composable
private fun IsiDetail(
    detail: DetailProduk,
    ulasanState: UlasanUiState,
    isAdmin: Boolean,
    onKataKunci: (String) -> Unit,
    onRating: (Int?) -> Unit,
    onUbahUlasan: (Ulasan) -> Unit,
    onHapusUlasan: (Ulasan) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            GambarAlat(
                gambarUrl = detail.gambarUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            )
        }
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = detail.namaKategori,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = detail.namaAlat,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = detail.merek,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "${formatRupiah(detail.hargaPerHari)}/hari",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (detail.stok > 0) "Stok tersedia: ${detail.stok}" else "Stok habis",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (detail.stok > 0) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BarisBintang(rating = detail.rataRataRating)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (detail.jumlahUlasan > 0) {
                            "${detail.rataRataRating} (${detail.jumlahUlasan} ulasan)"
                        } else {
                            "Belum ada rating"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        item { BagianTeks(judul = "Spesifikasi", isi = detail.spesifikasi) }
        item { BagianTeks(judul = "Kelengkapan", isi = detail.kelengkapan) }
        item {
            Text(
                text = "Ulasan (${detail.jumlahUlasan})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            )
        }
        // REQ-REV-05: cari kata kunci komentar
        item {
            OutlinedTextField(
                value = ulasanState.kataKunci,
                onValueChange = onKataKunci,
                placeholder = { Text("Cari komentar") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }
        // REQ-REV-05: filter jumlah bintang
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = ulasanState.ratingTerpilih == null,
                        onClick = { onRating(null) },
                        label = { Text("Semua") }
                    )
                }
                items((5 downTo 1).toList()) { bintang ->
                    FilterChip(
                        selected = ulasanState.ratingTerpilih == bintang,
                        onClick = { onRating(bintang) },
                        label = { Text("$bintang ★") }
                    )
                }
            }
        }
        when {
            ulasanState.isLoading && ulasanState.daftarUlasan.isEmpty() -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(modifier = Modifier.size(24.dp)) }
            }

            ulasanState.daftarUlasan.isEmpty() -> item {
                Text(
                    text = if (ulasanState.kataKunci.isBlank() && ulasanState.ratingTerpilih == null) {
                        "Belum ada ulasan untuk alat ini"
                    } else {
                        "Ulasan tidak ditemukan"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            else -> items(ulasanState.daftarUlasan, key = { it.idUlasan }) { ulasan ->
                val milikSaya = ulasan.idUser == ulasanState.idSaya
                KartuUlasan(
                    ulasan = ulasan,
                    bisaUbah = !isAdmin && milikSaya,
                    bisaHapus = isAdmin || milikSaya,
                    onUbah = { onUbahUlasan(ulasan) },
                    onHapus = { onHapusUlasan(ulasan) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun BagianTeks(judul: String, isi: String?) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = judul,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (isi.isNullOrBlank()) "-" else isi,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// REQ-REV-03 dan REQ-REV-04: pemilik bisa ubah/hapus, Admin bisa hapus (moderasi)
@Composable
private fun KartuUlasan(
    ulasan: Ulasan,
    bisaUbah: Boolean,
    bisaHapus: Boolean,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ulasan.namaLengkap,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = ulasan.createdAt?.let { formatTanggal(it) }.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (bisaUbah) {
                    IconButton(onClick = onUbah) {
                        Icon(Icons.Filled.Edit, contentDescription = "Ubah ulasan")
                    }
                }
                if (bisaHapus) {
                    IconButton(onClick = onHapus) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Hapus ulasan",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            BarisBintang(rating = ulasan.rating.toDouble(), ukuran = 14.dp)
            if (!ulasan.komentar.isNullOrBlank()) {
                Text(text = ulasan.komentar, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}