package com.faizsltn.rentcam.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.ui.components.DialogKonfirmasi
import com.faizsltn.rentcam.ui.components.KartuProduk
import com.faizsltn.rentcam.ui.components.PesanKosong
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel
import com.faizsltn.rentcam.viewmodel.ProdukViewModel

@Composable
fun HalamanProduk(
    isAdmin: Boolean,
    onProdukDipilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onTambah: () -> Unit = {},
    onUbah: (Int) -> Unit = {},
    viewModel: ProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.pesan) {
        uiState.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    // Muat ulang setiap halaman tampil lagi, misalnya setelah kembali dari Form Produk
    LifecycleResumeEffect(Unit) {
        viewModel.muatProduk()
        viewModel.muatKategori()
        onPauseOrDispose { }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            // Tombol (+) tambah produk, khusus Admin (REQ-PRD-01)
            if (isAdmin) {
                FloatingActionButton(
                    onClick = onTambah,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah produk")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // REQ-PRD-05: cari berdasarkan nama alat atau merek
            OutlinedTextField(
                value = uiState.kataKunci,
                onValueChange = viewModel::ubahKataKunci,
                placeholder = { Text("Cari nama alat atau merek") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // REQ-PRD-05: filter kategori, beserta jumlah produknya
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.idKategoriTerpilih == null,
                        onClick = { viewModel.pilihKategori(null) },
                        label = { Text("Semua") }
                    )
                }
                items(uiState.daftarKategori, key = { it.idKategori }) { kategori ->
                    FilterChip(
                        selected = uiState.idKategoriTerpilih == kategori.idKategori,
                        onClick = { viewModel.pilihKategori(kategori.idKategori) },
                        label = { Text("${kategori.namaKategori} (${kategori.jumlahProduk})") }
                    )
                }
            }

            when {
                uiState.isLoading && uiState.daftarProduk.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                uiState.galatMuat != null -> PesanKosong(
                    pesan = uiState.galatMuat ?: "",
                    teksTombol = "Coba lagi",
                    onTombol = { viewModel.muatProduk() }
                )

                uiState.daftarProduk.isEmpty() -> PesanKosong(
                    pesan = if (uiState.kataKunci.isBlank() && uiState.idKategoriTerpilih == null) {
                        "Belum ada produk"
                    } else {
                        "Produk tidak ditemukan"
                    }
                )

                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.daftarProduk, key = { it.idProduk }) { produk ->
                        KartuProduk(
                            produk = produk,
                            isAdmin = isAdmin,
                            onClick = { onProdukDipilih(produk.idProduk) },
                            onUbah = { onUbah(produk.idProduk) },
                            onHapus = { viewModel.mintaHapus(produk) }
                        )
                    }
                }
            }
        }
    }

    // REQ-PRD-04 dan NFR-SAFE-01: konfirmasi sebelum menghapus
    uiState.produkDihapus?.let { produk ->
        DialogKonfirmasi(
            judul = "Hapus produk",
            pesan = "Hapus produk \"${produk.namaAlat}\"? Tindakan ini tidak dapat dibatalkan.",
            teksKonfirmasi = "Hapus",
            onKonfirmasi = viewModel::konfirmasiHapus,
            onBatal = viewModel::batalHapus
        )
    }
}