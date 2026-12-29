package com.faizsltn.rentcam.ui.screen

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.data.model.Kategori
import com.faizsltn.rentcam.ui.components.DialogKonfirmasi
import com.faizsltn.rentcam.ui.components.KolomInput
import com.faizsltn.rentcam.ui.components.PesanKosong
import com.faizsltn.rentcam.viewmodel.FormKategori
import com.faizsltn.rentcam.viewmodel.KategoriViewModel
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel

@Composable
fun HalamanKategori(
    isAdmin: Boolean,
    modifier: Modifier = Modifier,
    onKategoriDipilih: (Kategori) -> Unit = {},
    viewModel: KategoriViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Muat ulang setiap halaman tampil lagi, supaya jumlah produk per kategori selalu terbaru
    LifecycleResumeEffect(Unit) {
        viewModel.muatKategori()
        onPauseOrDispose { }
    }

    LaunchedEffect(uiState.pesan) {
        uiState.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            // SRS 3.3.2: tombol (+) untuk menambah kategori, khusus Admin
            if (isAdmin) {
                FloatingActionButton(
                    onClick = viewModel::bukaFormTambah,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah kategori")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // REQ-KAT-05: pencarian kategori
            OutlinedTextField(
                value = uiState.kataKunci,
                onValueChange = viewModel::ubahKataKunci,
                placeholder = { Text("Cari kategori") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            when {
                uiState.isLoading && uiState.daftarKategori.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                uiState.galatMuat != null -> PesanKosong(
                    pesan = uiState.galatMuat ?: "",
                    teksTombol = "Coba lagi",
                    onTombol = { viewModel.muatKategori() }
                )

                uiState.daftarKategori.isEmpty() -> PesanKosong(
                    pesan = if (uiState.kataKunci.isBlank()) {
                        "Belum ada kategori"
                    } else {
                        "Kategori \"${uiState.kataKunci}\" tidak ditemukan"
                    }
                )

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(uiState.daftarKategori, key = { it.idKategori }) { kategori ->
                        KartuKategori(
                            kategori = kategori,
                            isAdmin = isAdmin,
                            onClick = { onKategoriDipilih(kategori) },
                            onUbah = { viewModel.bukaFormUbah(kategori) },
                            onHapus = { viewModel.mintaHapus(kategori) }
                        )
                    }
                }
            }
        }
    }

    uiState.form?.let { form ->
        DialogFormKategori(
            form = form,
            onNamaBerubah = viewModel::ubahNamaForm,
            onDeskripsiBerubah = viewModel::ubahDeskripsiForm,
            onSimpan = viewModel::simpanForm,
            onBatal = viewModel::tutupForm
        )
    }

    // NFR-SAFE-01: konfirmasi sebelum menghapus
    uiState.kategoriDihapus?.let { kategori ->
        DialogKonfirmasi(
            judul = "Hapus kategori",
            pesan = "Hapus kategori \"${kategori.namaKategori}\"? Tindakan ini tidak dapat dibatalkan.",
            teksKonfirmasi = "Hapus",
            onKonfirmasi = viewModel::konfirmasiHapus,
            onBatal = viewModel::batalHapus
        )
    }
}

// Kartu satu kategori: nama, deskripsi, jumlah produk (REQ-KAT-02)
@Composable
private fun KartuKategori(
    kategori: Kategori,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isAdmin) Modifier else Modifier.clickable(onClick = onClick))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = kategori.namaKategori,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = kategori.deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${kategori.jumlahProduk} produk",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            // SRS 3.3.2: ikon ubah dan hapus, khusus Admin
            if (isAdmin) {
                IconButton(onClick = onUbah) {
                    Icon(Icons.Filled.Edit, contentDescription = "Ubah kategori")
                }
                IconButton(onClick = onHapus) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus kategori",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// Dialog form tambah/ubah kategori (REQ-KAT-01, REQ-KAT-03)
@Composable
private fun DialogFormKategori(
    form: FormKategori,
    onNamaBerubah: (String) -> Unit,
    onDeskripsiBerubah: (String) -> Unit,
    onSimpan: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!form.isMenyimpan) onBatal() },
        title = { Text(if (form.idKategori == null) "Tambah kategori" else "Ubah kategori") },
        text = {
            Column {
                KolomInput(
                    nilai = form.nama,
                    onNilaiBerubah = onNamaBerubah,
                    label = "Nama kategori",
                    placeholder = "contoh: Drone",
                    pesanError = form.errorNama,
                    keteranganBantuan = "Wajib, unik, maksimal 50 karakter"
                )
                KolomInput(
                    nilai = form.deskripsi,
                    onNilaiBerubah = onDeskripsiBerubah,
                    label = "Deskripsi",
                    placeholder = "contoh: Drone untuk foto dan video udara",
                    pesanError = form.errorDeskripsi,
                    minLines = 3
                )
                form.errorUmum?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSimpan, enabled = !form.isMenyimpan) {
                if (form.isMenyimpan) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !form.isMenyimpan) { Text("Batal") }
        }
    )
}