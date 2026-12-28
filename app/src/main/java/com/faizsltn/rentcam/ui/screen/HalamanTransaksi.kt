package com.faizsltn.rentcam.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.data.model.MetodePembayaran
import com.faizsltn.rentcam.data.model.StatusTransaksi
import com.faizsltn.rentcam.data.model.Transaksi
import com.faizsltn.rentcam.ui.components.ChipStatus
import com.faizsltn.rentcam.ui.components.PesanKosong
import com.faizsltn.rentcam.ui.components.formatRupiah
import com.faizsltn.rentcam.ui.components.formatTanggal
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel
import com.faizsltn.rentcam.viewmodel.TransaksiViewModel
import androidx.compose.runtime.LaunchedEffect

@Composable
fun HalamanTransaksi(
    isAdmin: Boolean,
    onTransaksiDipilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    statusAwal: String? = null,
    onStatusAwalDipakai: () -> Unit = {},
    viewModel: TransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // REQ-DSB-04: dibuka dari kartu Dashboard dengan filter status
    LaunchedEffect(statusAwal) {
        if (statusAwal != null) {
            viewModel.aturStatus(statusAwal)
            onStatusAwalDipakai()
        }
    }

    // Muat ulang setiap kembali ke halaman ini (status bisa berubah)
    LifecycleResumeEffect(Unit) {
        viewModel.muatTransaksi()
        onPauseOrDispose { }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // REQ-TRX-04: Penyewa melihat miliknya, Admin melihat semua
        Text(
            text = if (isAdmin) "Semua Transaksi" else "Transaksi Saya",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
        )

        // REQ-TRX-07: cari kode booking atau nama alat
        OutlinedTextField(
            value = uiState.kataKunci,
            onValueChange = viewModel::ubahKataKunci,
            placeholder = { Text("Cari kode booking atau nama alat") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // REQ-TRX-07: filter berdasarkan status
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = uiState.statusTerpilih == null,
                    onClick = { viewModel.pilihStatus(null) },
                    label = { Text("Semua") }
                )
            }
            items(StatusTransaksi.semua) { status ->
                FilterChip(
                    selected = uiState.statusTerpilih == status,
                    onClick = { viewModel.pilihStatus(status) },
                    label = { Text(StatusTransaksi.label(status)) }
                )
            }
        }

        when {
            uiState.isLoading && uiState.daftarTransaksi.isEmpty() -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            uiState.galatMuat != null -> PesanKosong(
                pesan = uiState.galatMuat ?: "",
                teksTombol = "Coba lagi",
                onTombol = { viewModel.muatTransaksi() }
            )

            uiState.daftarTransaksi.isEmpty() -> PesanKosong(
                pesan = when {
                    uiState.kataKunci.isNotBlank() || uiState.statusTerpilih != null -> "Transaksi tidak ditemukan"
                    isAdmin -> "Belum ada transaksi"
                    else -> "Belum ada transaksi.\nAjukan sewa dari menu Daftar Sewa."
                }
            )

            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.daftarTransaksi, key = { it.idTransaksi }) { transaksi ->
                    KartuTransaksi(
                        transaksi = transaksi,
                        isAdmin = isAdmin,
                        onClick = { onTransaksiDipilih(transaksi.idTransaksi) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuTransaksi(
    transaksi: Transaksi,
    isAdmin: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = transaksi.kodeBooking,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                ChipStatus(status = transaksi.statusTransaksi)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = transaksi.daftarAlat.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${formatTanggal(transaksi.tanggalMulai)} · ${transaksi.durasiHari} hari",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isAdmin) {
                Text(
                    text = "Penyewa: ${transaksi.namaPenyewa}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = MetodePembayaran.label(transaksi.metodePembayaran),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatRupiah(transaksi.totalHarga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}