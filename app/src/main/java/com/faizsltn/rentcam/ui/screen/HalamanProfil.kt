package com.faizsltn.rentcam.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.data.model.Pengguna
import com.faizsltn.rentcam.ui.components.KolomInput
import com.faizsltn.rentcam.ui.components.PesanKosong
import com.faizsltn.rentcam.ui.components.formatTanggal
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel
import com.faizsltn.rentcam.viewmodel.ProfilUiState
import com.faizsltn.rentcam.viewmodel.ProfilViewModel

@Composable
fun HalamanProfil(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilkanDialogKeluar by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.pesan) {
        uiState.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Profil",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            val profil = uiState.profil
            when {
                profil == null && uiState.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                profil == null -> PesanKosong(
                    pesan = uiState.galat ?: "Profil tidak dapat dimuat",
                    teksTombol = "Coba lagi",
                    onTombol = viewModel::muatProfil
                )

                else -> {
                    KepalaProfil(profil)
                    if (uiState.isMengubah) {
                        FormProfil(
                            uiState = uiState,
                            email = profil.email,
                            onNama = viewModel::ubahNama,
                            onTelepon = viewModel::ubahTelepon,
                            onAlamat = viewModel::ubahAlamat,
                            onSimpan = viewModel::simpan,
                            onBatal = viewModel::batalUbah
                        )
                    } else {
                        InfoProfil(profil = profil, onUbah = viewModel::mulaiUbah)
                    }
                }
            }

            // REQ-AUTH-06: keluar dari akun
            Button(
                onClick = { tampilkanDialogKeluar = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Keluar")
            }
        }
    }

    // REQ-AUTH-06 dan NFR-SAFE-01: konfirmasi sebelum logout
    if (tampilkanDialogKeluar) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogKeluar = false },
            title = { Text("Keluar") },
            text = { Text("Apakah Anda yakin ingin keluar dari akun ini?") },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanDialogKeluar = false
                    onLogout()
                }) { Text("Keluar") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialogKeluar = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun KepalaProfil(profil: Pengguna) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.AccountCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = profil.namaLengkap,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(text = profil.email, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = if (profil.role == "ADMIN") "Admin" else "Penyewa",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

// REQ-USR-02: data akun yang sedang login
@Composable
private fun InfoProfil(profil: Pengguna, onUbah: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BarisProfil("Nama lengkap", profil.namaLengkap)
            BarisProfil("Email", profil.email)
            BarisProfil("No. telepon", profil.noTelepon ?: "-")
            BarisProfil("Alamat", if (profil.alamat.isNullOrBlank()) "-" else profil.alamat)
            BarisProfil("Status akun", if (profil.statusAkun == "AKTIF") "Aktif" else "Nonaktif")
            profil.createdAt?.let { BarisProfil("Terdaftar sejak", formatTanggal(it)) }
            OutlinedButton(onClick = onUbah, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ubah Profil")
            }
        }
    }
}

// REQ-USR-03: ubah nama, telepon, dan alamat (email tidak bisa diubah)
@Composable
private fun FormProfil(
    uiState: ProfilUiState,
    email: String,
    onNama: (String) -> Unit,
    onTelepon: (String) -> Unit,
    onAlamat: (String) -> Unit,
    onSimpan: () -> Unit,
    onBatal: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            KolomInput(
                nilai = uiState.nama,
                onNilaiBerubah = onNama,
                label = "Nama lengkap",
                pesanError = uiState.errorNama
            )
            KolomInput(
                nilai = uiState.telepon,
                onNilaiBerubah = onTelepon,
                label = "No. telepon",
                pesanError = uiState.errorTelepon,
                keteranganBantuan = "10-15 digit angka",
                keyboardType = KeyboardType.Phone
            )
            KolomInput(
                nilai = uiState.alamat,
                onNilaiBerubah = onAlamat,
                label = "Alamat (opsional)",
                pesanError = uiState.errorAlamat,
                minLines = 2
            )
            Text(
                text = "Email ($email) tidak dapat diubah",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.size(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onBatal,
                    enabled = !uiState.isMenyimpan,
                    modifier = Modifier.weight(1f)
                ) { Text("Batal") }
                Button(
                    onClick = onSimpan,
                    enabled = !uiState.isMenyimpan,
                    modifier = Modifier.weight(1f)
                ) {
                    if (uiState.isMenyimpan) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisProfil(label: String, nilai: String) {
    Row {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(text = nilai, style = MaterialTheme.typography.bodyMedium)
    }
}