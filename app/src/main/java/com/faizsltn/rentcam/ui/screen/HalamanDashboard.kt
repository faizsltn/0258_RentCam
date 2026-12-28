package com.faizsltn.rentcam.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.data.model.StatusTransaksi
import com.faizsltn.rentcam.data.model.StokMenipis
import com.faizsltn.rentcam.ui.components.PesanKosong
import com.faizsltn.rentcam.ui.components.warnaStatus
import com.faizsltn.rentcam.viewmodel.DashboardViewModel
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel

// Status yang ditampilkan sebagai kartu ringkasan (REQ-DSB-01)
private val STATUS_RINGKASAN = listOf(
    StatusTransaksi.MENUNGGU_PEMBAYARAN,
    StatusTransaksi.MENUNGGU_VERIFIKASI,
    StatusTransaksi.SIAP_DIAMBIL,
    StatusTransaksi.SEDANG_DISEWA
)

@Composable
fun HalamanDashboard(
    onStatusDipilih: (String) -> Unit,
    onProdukDipilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Data selalu terbaru setiap Dashboard dibuka
    LifecycleResumeEffect(Unit) {
        viewModel.muatDashboard()
        onPauseOrDispose { }
    }

    val dashboard = uiState.dashboard
    when {
        dashboard == null && uiState.isLoading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }

        dashboard == null -> PesanKosong(
            pesan = uiState.galat ?: "Dashboard tidak dapat dimuat",
            teksTombol = "Coba lagi",
            onTombol = viewModel::muatDashboard,
            modifier = modifier
        )

        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Ringkasan operasional toko",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // REQ-DSB-01 dan REQ-DSB-04: kartu jumlah transaksi per status
            item {
                Text(
                    text = "Transaksi Aktif",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    STATUS_RINGKASAN.chunked(2).forEach { baris ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            baris.forEach { status ->
                                KartuRingkasan(
                                    status = status,
                                    jumlah = dashboard.ringkasanStatus[status] ?: 0,
                                    onClick = { onStatusDipilih(status) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // REQ-DSB-02: total unit alat sedang disewa
            item { KartuUnitDisewa(total = dashboard.totalUnitDisewa) }

            // REQ-DSB-03: stok menipis atau habis
            item {
                Text(
                    text = "Stok Menipis (≤ 2 unit)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (dashboard.stokMenipis.isEmpty()) {
                item {
                    Text(
                        text = "Semua stok alat masih aman",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(dashboard.stokMenipis, key = { it.idProduk }) { produk ->
                    KartuStok(produk = produk, onClick = { onProdukDipilih(produk.idProduk) })
                }
            }
        }
    }
}

@Composable
private fun KartuRingkasan(
    status: String,
    jumlah: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = warnaStatus(status)
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = warna.copy(alpha = 0.12f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "$jumlah",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = warna
            )
            Text(
                text = StatusTransaksi.label(status),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Lihat transaksi",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun KartuUnitDisewa(total: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Inventory,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(text = "Unit alat sedang disewa", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "$total unit",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun KartuStok(produk: StokMenipis, onClick: () -> Unit) {
    val habis = produk.keterangan == "HABIS"
    val warna = if (habis) MaterialTheme.colorScheme.error else Color(0xFFE08A12)
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = produk.namaAlat,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${produk.merek} · ${produk.namaKategori}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Stok ${produk.stok}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = warna.copy(alpha = 0.15f),
                    contentColor = warna,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (habis) "Habis" else "Menipis",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}