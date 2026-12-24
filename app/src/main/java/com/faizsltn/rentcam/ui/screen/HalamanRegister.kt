package com.faizsltn.rentcam.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.ui.components.KolomInput
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel
import com.faizsltn.rentcam.viewmodel.RegisterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanRegister(
    onKembali: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Snackbar galat, misalnya "Email sudah digunakan"
    LaunchedEffect(uiState.pesanGalat) {
        uiState.pesanGalat?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanGalatDitampilkan()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Akun") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Buat akun penyewa untuk mulai menyewa alat.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            KolomInput(
                nilai = uiState.namaLengkap,
                onNilaiBerubah = viewModel::ubahNama,
                label = "Nama lengkap",
                placeholder = "contoh: Budi Santoso",
                pesanError = uiState.errorNama
            )
            KolomInput(
                nilai = uiState.email,
                onNilaiBerubah = viewModel::ubahEmail,
                label = "Email",
                placeholder = "contoh: nama@gmail.com",
                pesanError = uiState.errorEmail,
                keyboardType = KeyboardType.Email
            )
            KolomInput(
                nilai = uiState.noTelepon,
                onNilaiBerubah = viewModel::ubahTelepon,
                label = "Nomor telepon",
                placeholder = "contoh: 081234567890",
                pesanError = uiState.errorTelepon,
                keteranganBantuan = "10-15 digit angka",
                keyboardType = KeyboardType.Phone
            )
            KolomInput(
                nilai = uiState.alamat,
                onNilaiBerubah = viewModel::ubahAlamat,
                label = "Alamat (opsional)",
                placeholder = "contoh: Bantul, Yogyakarta",
                pesanError = uiState.errorAlamat,
                minLines = 2
            )
            KolomInput(
                nilai = uiState.password,
                onNilaiBerubah = viewModel::ubahPassword,
                label = "Password",
                placeholder = "Minimal 6 karakter",
                pesanError = uiState.errorPassword,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                isPassword = true
            )
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = viewModel::register,
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Daftar")
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onKembali,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sudah punya akun? Masuk")
            }
        }
    }

    // Registrasi berhasil: tampilkan pesan lalu kembali ke Login (SRS 3.1.2)
    uiState.pesanBerhasil?.let { pesan ->
        AlertDialog(
            onDismissRequest = onKembali,
            title = { Text("Registrasi berhasil") },
            text = { Text(pesan) },
            confirmButton = {
                TextButton(onClick = onKembali) { Text("Ke halaman Login") }
            }
        )
    }
}