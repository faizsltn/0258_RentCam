package com.faizsltn.rentcam.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.data.model.Kategori
import com.faizsltn.rentcam.ui.components.GambarAlat
import com.faizsltn.rentcam.ui.components.KolomInput
import com.faizsltn.rentcam.viewmodel.FormProdukViewModel
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanFormProduk(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.pesanGalat) {
        uiState.pesanGalat?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanGalatDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isUbah) "Ubah Produk" else "Tambah Produk") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        }
    ) { innerPadding ->
        if (uiState.isMemuat) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                PilihKategori(
                    daftar = uiState.daftarKategori,
                    idTerpilih = uiState.idKategori,
                    pesanError = uiState.errorKategori,
                    onPilih = viewModel::pilihKategori
                )
                KolomInput(
                    nilai = uiState.namaAlat,
                    onNilaiBerubah = viewModel::ubahNama,
                    label = "Nama alat",
                    placeholder = "contoh: Sony A7 III",
                    pesanError = uiState.errorNama,
                    keteranganBantuan = "Wajib, maksimal 100 karakter"
                )
                KolomInput(
                    nilai = uiState.merek,
                    onNilaiBerubah = viewModel::ubahMerek,
                    label = "Merek",
                    placeholder = "contoh: Sony",
                    pesanError = uiState.errorMerek,
                    keteranganBantuan = "Wajib, maksimal 50 karakter"
                )
                KolomInput(
                    nilai = uiState.spesifikasi,
                    onNilaiBerubah = viewModel::ubahSpesifikasi,
                    label = "Spesifikasi",
                    placeholder = "contoh: Sensor 24MP full frame, video 4K",
                    minLines = 3
                )
                KolomInput(
                    nilai = uiState.kelengkapan,
                    onNilaiBerubah = viewModel::ubahKelengkapan,
                    label = "Kelengkapan",
                    placeholder = "contoh: 2 baterai, charger, strap",
                    minLines = 3
                )
                KolomInput(
                    nilai = uiState.harga,
                    onNilaiBerubah = viewModel::ubahHarga,
                    label = "Harga sewa per hari (Rp)",
                    placeholder = "contoh: 150000",
                    pesanError = uiState.errorHarga,
                    keteranganBantuan = "Bilangan bulat lebih dari 0",
                    keyboardType = KeyboardType.Number
                )
                KolomInput(
                    nilai = uiState.stok,
                    onNilaiBerubah = viewModel::ubahStok,
                    label = "Stok",
                    placeholder = "contoh: 3",
                    pesanError = uiState.errorStok,
                    keteranganBantuan = "Bilangan bulat minimal 0",
                    keyboardType = KeyboardType.Number
                )
                KolomInput(
                    nilai = uiState.gambarUrl,
                    onNilaiBerubah = viewModel::ubahGambar,
                    label = "URL gambar",
                    placeholder = "https://...",
                    pesanError = uiState.errorGambar,
                    keteranganBantuan = "Opsional. Kosongkan untuk memakai ikon default",
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done
                )

                Text(
                    text = "Pratinjau gambar",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
                GambarAlat(
                    gambarUrl = uiState.gambarUrl.ifBlank { null },
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = viewModel::simpan,
                    enabled = !uiState.isMenyimpan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (uiState.isMenyimpan) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Simpan")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Berhasil disimpan: tampilkan pesan dari server lalu kembali
    uiState.pesanBerhasil?.let { pesan ->
        AlertDialog(
            onDismissRequest = onKembali,
            title = { Text("Berhasil") },
            text = { Text(pesan) },
            confirmButton = { TextButton(onClick = onKembali) { Text("OK") } }
        )
    }
}

// Pilihan kategori dalam bentuk dropdown Material 3 (REQ-PRD-01)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PilihKategori(
    daftar: List<Kategori>,
    idTerpilih: Int?,
    pesanError: String?,
    onPilih: (Int) -> Unit
) {
    var terbuka by remember { mutableStateOf(false) }
    val namaTerpilih = daftar.firstOrNull { it.idKategori == idTerpilih }?.namaKategori.orEmpty()

    ExposedDropdownMenuBox(
        expanded = terbuka,
        onExpandedChange = { terbuka = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = namaTerpilih,
            onValueChange = {},
            readOnly = true,
            label = { Text("Kategori") },
            placeholder = { Text("Pilih kategori") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = terbuka) },
            isError = pesanError != null,
            supportingText = if (pesanError != null) {
                { Text(pesanError) }
            } else null,
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false }
        ) {
            // Kalau daftar kategori gagal dimuat atau masih kosong
            if (daftar.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Kategori belum tersedia") },
                    onClick = { terbuka = false },
                    enabled = false
                )
            }
            daftar.forEach { kategori ->
                DropdownMenuItem(
                    text = { Text(kategori.namaKategori) },
                    onClick = {
                        onPilih(kategori.idKategori)
                        terbuka = false
                    }
                )
            }
        }
    }
}