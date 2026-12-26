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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.faizsltn.rentcam.data.model.HasilAjukan
import com.faizsltn.rentcam.data.model.MetodePembayaran
import com.faizsltn.rentcam.data.model.StatusTransaksi
import com.faizsltn.rentcam.ui.components.GambarAlat
import com.faizsltn.rentcam.ui.components.KolomInput
import com.faizsltn.rentcam.ui.components.PesanKosong
import com.faizsltn.rentcam.ui.components.formatRupiah
import com.faizsltn.rentcam.ui.components.formatTanggal
import com.faizsltn.rentcam.viewmodel.DaftarSewaUiState
import com.faizsltn.rentcam.viewmodel.DaftarSewaViewModel
import com.faizsltn.rentcam.viewmodel.ItemDaftarSewa
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun HalamanDaftarSewa(
    viewModel: DaftarSewaViewModel,
    onBukaKatalog: () -> Unit,
    onLihatTransaksi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilkanKalender by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.pesanGalat) {
        uiState.pesanGalat?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanGalatDitampilkan()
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
        ) {
            Text(
                text = "Daftar Sewa",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
            )

            if (uiState.daftarItem.isEmpty()) {
                PesanKosong(
                    pesan = "Daftar Sewa masih kosong.\nPilih alat di Katalog lalu tekan \"Tambah ke Daftar Sewa\".",
                    teksTombol = "Buka Katalog",
                    onTombol = onBukaKatalog
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.daftarItem, key = { it.idProduk }) { item ->
                        KartuItemSewa(
                            item = item,
                            onKurang = { viewModel.ubahJumlah(item.idProduk, item.jumlah - 1) },
                            onTambah = { viewModel.ubahJumlah(item.idProduk, item.jumlah + 1) },
                            onHapus = { viewModel.hapusAlat(item.idProduk) }
                        )
                    }
                    item {
                        FormSewa(
                            uiState = uiState,
                            onBukaKalender = { tampilkanKalender = true },
                            onDurasiBerubah = viewModel::ubahDurasi,
                            onMetodeDipilih = viewModel::pilihMetode
                        )
                    }
                    item { RingkasanBiaya(uiState) }
                    item {
                        Button(
                            onClick = viewModel::ajukan,
                            enabled = !uiState.isMengajukan,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            if (uiState.isMengajukan) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Ajukan Sewa")
                            }
                        }
                    }
                }
            }
        }
    }

    if (tampilkanKalender) {
        DialogTanggal(
            awal = uiState.tanggalMulai,
            onPilih = { millis ->
                viewModel.pilihTanggal(millis)
                tampilkanKalender = false
            },
            onBatal = { tampilkanKalender = false }
        )
    }

    // REQ-TRX-01: tampilkan kode booking setelah berhasil diajukan
    uiState.hasil?.let { hasil ->
        DialogHasil(
            hasil = hasil,
            onLihatTransaksi = {
                viewModel.hasilDitampilkan()
                onLihatTransaksi()
            },
            onTutup = viewModel::hasilDitampilkan
        )
    }
}

// Satu alat di Daftar Sewa dengan pengatur jumlah unit (≥ 1 dan ≤ stok)
@Composable
private fun KartuItemSewa(
    item: ItemDaftarSewa,
    onKurang: () -> Unit,
    onTambah: () -> Unit,
    onHapus: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GambarAlat(
                gambarUrl = item.gambarUrl,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.namaAlat,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.namaKategori,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${formatRupiah(item.hargaPerHari)}/hari",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onKurang, enabled = item.jumlah > 1) {
                        Icon(Icons.Filled.Remove, contentDescription = "Kurangi jumlah")
                    }
                    Text(text = "${item.jumlah}", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onTambah, enabled = item.jumlah < item.stok) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah jumlah")
                    }
                    Text(
                        text = "maks. ${item.stok}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onHapus) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Hapus dari Daftar Sewa",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// Tanggal mulai, durasi, dan metode pembayaran (REQ-TRX-01)
@Composable
private fun FormSewa(
    uiState: DaftarSewaUiState,
    onBukaKalender: () -> Unit,
    onDurasiBerubah: (String) -> Unit,
    onMetodeDipilih: (String) -> Unit
) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Text(
            text = "Detail Sewa",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = uiState.tanggalMulai?.let { formatTanggal(it) }.orEmpty(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal mulai") },
                placeholder = { Text("Pilih tanggal") },
                trailingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                isError = uiState.errorTanggal != null,
                supportingText = if (uiState.errorTanggal != null) {
                    { Text(uiState.errorTanggal) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )
            // Lapisan transparan supaya seluruh kolom bisa ditekan untuk membuka kalender
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(onClick = onBukaKalender)
            )
        }

        KolomInput(
            nilai = uiState.durasi,
            onNilaiBerubah = onDurasiBerubah,
            label = "Durasi sewa (hari)",
            pesanError = uiState.errorDurasi,
            keteranganBantuan = "Minimal 1 hari",
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        )

        Text(
            text = "Metode pembayaran",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = uiState.metode == MetodePembayaran.TRANSFER,
                onClick = { onMetodeDipilih(MetodePembayaran.TRANSFER) },
                label = { Text("Transfer") }
            )
            FilterChip(
                selected = uiState.metode == MetodePembayaran.BAYAR_DI_TEMPAT,
                onClick = { onMetodeDipilih(MetodePembayaran.BAYAR_DI_TEMPAT) },
                label = { Text("Bayar di Tempat") }
            )
        }
        Text(
            text = if (uiState.metode == MetodePembayaran.TRANSFER) {
                "Unggah foto bukti transfer di menu Transaksi setelah sewa diajukan."
            } else {
                "Pembayaran dilakukan di toko saat mengambil alat."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Ringkasan biaya: Σ(harga per hari × unit) × durasi (SRS Bab 6)
@Composable
private fun RingkasanBiaya(uiState: DaftarSewaUiState) {
    val biayaPerHari = uiState.daftarItem.sumOf { it.hargaPerHari * it.jumlah }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BarisRingkasan("Jumlah alat", "${uiState.daftarItem.size} alat (${uiState.jumlahUnit} unit)")
            BarisRingkasan("Biaya per hari", formatRupiah(biayaPerHari))
            BarisRingkasan("Durasi", "${uiState.durasiHari} hari")
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Total biaya",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatRupiah(uiState.totalBiaya),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            // SRS 3.5: ketentuan jaminan KTP/KTM untuk kedua metode pembayaran
            Text(
                text = "Saat mengambil alat, bawa KTP/KTM asli sebagai jaminan. KTP/KTM dikembalikan saat alat dikembalikan.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun BarisRingkasan(label: String, nilai: String) {
    Row {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(text = nilai, style = MaterialTheme.typography.bodyMedium)
    }
}

// Kalender: tanggal sebelum hari ini tidak bisa dipilih (REQ-TRX-01)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogTanggal(
    awal: LocalDate?,
    onPilih: (Long) -> Unit,
    onBatal: () -> Unit
) {
    val hariIniUtc = remember {
        LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = awal?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= hariIniUtc
            override fun isSelectableYear(year: Int): Boolean = year >= LocalDate.now().year
        }
    )
    DatePickerDialog(
        onDismissRequest = onBatal,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let(onPilih) },
                enabled = state.selectedDateMillis != null
            ) { Text("Pilih") }
        },
        dismissButton = { TextButton(onClick = onBatal) { Text("Batal") } }
    ) {
        DatePicker(state = state)
    }
}

@Composable
private fun DialogHasil(
    hasil: HasilAjukan,
    onLihatTransaksi: () -> Unit,
    onTutup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text("Sewa berhasil diajukan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Kode booking", style = MaterialTheme.typography.labelMedium)
                Text(
                    text = hasil.kodeBooking,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text("Total biaya: ${formatRupiah(hasil.totalHarga)}")
                Text("Status: ${StatusTransaksi.label(hasil.statusTransaksi)}")
                Text(
                    text = if (hasil.statusTransaksi == StatusTransaksi.MENUNGGU_PEMBAYARAN) {
                        "Silakan unggah foto bukti transfer di menu Transaksi."
                    } else {
                        "Tunjukkan kode booking dan bawa KTP/KTM asli saat mengambil alat di toko."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = { TextButton(onClick = onLihatTransaksi) { Text("Lihat Transaksi") } },
        dismissButton = { TextButton(onClick = onTutup) { Text("Tutup") } }
    )
}