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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.data.model.Pengguna
import com.faizsltn.rentcam.ui.components.DialogKonfirmasi
import com.faizsltn.rentcam.ui.components.KolomInput
import com.faizsltn.rentcam.ui.components.PesanKosong
import com.faizsltn.rentcam.viewmodel.FormPengguna
import com.faizsltn.rentcam.viewmodel.PenggunaViewModel
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel

@Composable
fun HalamanPengguna(
    modifier: Modifier = Modifier,
    viewModel: PenggunaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.pesan) {
        uiState.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.muatPengguna()
        onPauseOrDispose { }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            // REQ-USR-01: Admin menambah akun
            FloatingActionButton(
                onClick = viewModel::bukaFormTambah,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = "Tambah akun")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = "Kelola Pengguna",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
            )

            // REQ-USR-05: cari nama atau email
            OutlinedTextField(
                value = uiState.kataKunci,
                onValueChange = viewModel::ubahKataKunci,
                placeholder = { Text("Cari nama atau email") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when {
                uiState.isLoading && uiState.daftarPengguna.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                uiState.galatMuat != null -> PesanKosong(
                    pesan = uiState.galatMuat ?: "",
                    teksTombol = "Coba lagi",
                    onTombol = { viewModel.muatPengguna() }
                )

                uiState.daftarPengguna.isEmpty() -> PesanKosong(
                    pesan = if (uiState.kataKunci.isBlank()) "Belum ada pengguna" else "Pengguna tidak ditemukan"
                )

                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.daftarPengguna, key = { it.idUser }) { pengguna ->
                        KartuPengguna(
                            pengguna = pengguna,
                            isSaya = pengguna.idUser == uiState.idSaya,
                            onUbahStatus = { viewModel.mintaUbahStatus(pengguna) },
                            onHapus = { viewModel.mintaHapus(pengguna) }
                        )
                    }
                }
            }
        }
    }

    uiState.form?.let { form ->
        DialogFormPengguna(
            form = form,
            onNama = viewModel::ubahNamaForm,
            onEmail = viewModel::ubahEmailForm,
            onTelepon = viewModel::ubahTeleponForm,
            onAlamat = viewModel::ubahAlamatForm,
            onPassword = viewModel::ubahPasswordForm,
            onRole = viewModel::pilihRoleForm,
            onSimpan = viewModel::simpanForm,
            onBatal = viewModel::tutupForm
        )
    }

    // REQ-USR-03: konfirmasi ubah status akun
    uiState.penggunaUbahStatus?.let { p ->
        val nonaktifkan = p.statusAkun == "AKTIF"
        AlertDialog(
            onDismissRequest = viewModel::batalUbahStatus,
            title = { Text(if (nonaktifkan) "Nonaktifkan akun" else "Aktifkan akun") },
            text = {
                Text(
                    if (nonaktifkan) {
                        "Akun \"${p.namaLengkap}\" tidak akan bisa login dan langsung keluar dari semua perangkat."
                    } else {
                        "Akun \"${p.namaLengkap}\" akan dapat login kembali."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::konfirmasiUbahStatus) {
                    Text(if (nonaktifkan) "Nonaktifkan" else "Aktifkan")
                }
            },
            dismissButton = { TextButton(onClick = viewModel::batalUbahStatus) { Text("Batal") } }
        )
    }

    // REQ-USR-04 dan NFR-SAFE-01: konfirmasi hapus
    uiState.penggunaDihapus?.let { p ->
        DialogKonfirmasi(
            judul = "Hapus akun",
            pesan = "Hapus akun \"${p.namaLengkap}\"? Tindakan ini tidak dapat dibatalkan.",
            teksKonfirmasi = "Hapus",
            onKonfirmasi = viewModel::konfirmasiHapus,
            onBatal = viewModel::batalHapus
        )
    }
}

// REQ-USR-02: nama, email, role, dan status akun
@Composable
private fun KartuPengguna(
    pengguna: Pengguna,
    isSaya: Boolean,
    onUbahStatus: () -> Unit,
    onHapus: () -> Unit
) {
    val aktif = pengguna.statusAkun == "AKTIF"
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pengguna.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = pengguna.email, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = pengguna.noTelepon ?: "-",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LabelKecil(
                    teks = if (pengguna.role == "ADMIN") "Admin" else "Penyewa",
                    warna = if (pengguna.role == "ADMIN") Color(0xFF2F6FDB) else Color(0xFFE08A12)
                )
            }
            Spacer(Modifier.size(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LabelKecil(
                    teks = if (aktif) "Aktif" else "Nonaktif",
                    warna = if (aktif) Color(0xFF2E7D32) else Color.Gray
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${pengguna.jumlahTransaksi} transaksi",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (isSaya) {
                    // Akun sendiri tidak bisa dinonaktifkan atau dihapus
                    Text(
                        text = "Akun Anda",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                } else {
                    Switch(checked = aktif, onCheckedChange = { onUbahStatus() })
                    IconButton(onClick = onHapus) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Hapus akun",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabelKecil(teks: String, warna: Color) {
    Surface(
        color = warna.copy(alpha = 0.15f),
        contentColor = warna,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// REQ-USR-01: form tambah akun Admin atau Penyewa
@Composable
private fun DialogFormPengguna(
    form: FormPengguna,
    onNama: (String) -> Unit,
    onEmail: (String) -> Unit,
    onTelepon: (String) -> Unit,
    onAlamat: (String) -> Unit,
    onPassword: (String) -> Unit,
    onRole: (String) -> Unit,
    onSimpan: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!form.isMenyimpan) onBatal() },
        title = { Text("Tambah akun") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                KolomInput(nilai = form.nama, onNilaiBerubah = onNama, label = "Nama lengkap", pesanError = form.errorNama)
                KolomInput(
                    nilai = form.email,
                    onNilaiBerubah = onEmail,
                    label = "Email",
                    pesanError = form.errorEmail,
                    keyboardType = KeyboardType.Email
                )
                KolomInput(
                    nilai = form.telepon,
                    onNilaiBerubah = onTelepon,
                    label = "No. telepon",
                    pesanError = form.errorTelepon,
                    keyboardType = KeyboardType.Phone
                )
                KolomInput(
                    nilai = form.alamat,
                    onNilaiBerubah = onAlamat,
                    label = "Alamat (opsional)",
                    pesanError = form.errorAlamat
                )
                KolomInput(
                    nilai = form.password,
                    onNilaiBerubah = onPassword,
                    label = "Password",
                    pesanError = form.errorPassword,
                    keteranganBantuan = "Minimal 6 karakter",
                    isPassword = true,
                    imeAction = ImeAction.Done
                )
                Text(text = "Role", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = form.role == "PENYEWA",
                        onClick = { onRole("PENYEWA") },
                        label = { Text("Penyewa") }
                    )
                    FilterChip(
                        selected = form.role == "ADMIN",
                        onClick = { onRole("ADMIN") },
                        label = { Text("Admin") }
                    )
                }
                form.errorUmum?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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