package com.faizsltn.rentcam.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.faizsltn.rentcam.data.model.DetailSewa
import com.faizsltn.rentcam.data.model.DetailTransaksi
import com.faizsltn.rentcam.data.model.MetodePembayaran
import com.faizsltn.rentcam.data.model.StatusTransaksi
import com.faizsltn.rentcam.data.remote.RetrofitClient
import com.faizsltn.rentcam.ui.components.ChipStatus
import com.faizsltn.rentcam.ui.components.DialogKonfirmasi
import com.faizsltn.rentcam.ui.components.DialogUlasan
import com.faizsltn.rentcam.ui.components.InfoRekening
import com.faizsltn.rentcam.ui.components.PesanKosong
import com.faizsltn.rentcam.ui.components.formatRupiah
import com.faizsltn.rentcam.ui.components.formatTanggal
import com.faizsltn.rentcam.viewmodel.DetailTransaksiUiState
import com.faizsltn.rentcam.viewmodel.DetailTransaksiViewModel
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailTransaksi(
    isAdmin: Boolean,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailTransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // REQ-TRX-02: foto dipilih lewat Photo Picker (tanpa izin akses penyimpanan)
    val pemilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.unggahBukti(uri)
    }

    LaunchedEffect(uiState.pesan) {
        uiState.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    // Setelah dibatalkan, kembali ke daftar transaksi
    LaunchedEffect(uiState.dibatalkan) {
        if (uiState.dibatalkan) onKembali()
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Transaksi") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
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
                    pesan = uiState.galat ?: "Transaksi tidak ditemukan",
                    teksTombol = "Coba lagi",
                    onTombol = viewModel::muatDetail
                )

                else -> IsiDetailTransaksi(
                    detail = detail,
                    uiState = uiState,
                    isAdmin = isAdmin,
                    onPilihFoto = {
                        pemilihFoto.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onUbahStatus = viewModel::mintaUbahStatus,
                    onBatal = viewModel::mintaBatal,
                    onBeriUlasan = viewModel::bukaFormUlasan
                )
            }
        }
    }

    // REQ-TRX-05: konfirmasi perubahan status oleh Admin
    uiState.statusDikonfirmasi?.let { statusBaru ->
        AlertDialog(
            onDismissRequest = viewModel::batalUbahStatus,
            title = { Text(labelAksi(statusBaru)) },
            text = { Text(pesanKonfirmasi(statusBaru)) },
            confirmButton = {
                TextButton(onClick = viewModel::konfirmasiUbahStatus) { Text("Ya, lanjutkan") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::batalUbahStatus) { Text("Batal") }
            }
        )
    }

    // REQ-TRX-06: konfirmasi pembatalan
    if (uiState.konfirmasiBatal) {
        DialogKonfirmasi(
            judul = "Batalkan transaksi",
            pesan = "Batalkan transaksi ${uiState.detail?.kodeBooking.orEmpty()}? " +
                    "Stok alat akan dikembalikan dan data transaksi dihapus.",
            teksKonfirmasi = "Ya, batalkan",
            onKonfirmasi = viewModel::konfirmasiBatal,
            onBatal = viewModel::tutupKonfirmasiBatal
        )
    }

    // REQ-REV-01: beri ulasan alat dari transaksi Selesai
    uiState.formUlasan?.let { form ->
        DialogUlasan(
            form = form,
            onRating = viewModel::ubahRatingUlasan,
            onKomentar = viewModel::ubahKomentarUlasan,
            onSimpan = viewModel::simpanUlasan,
            onBatal = viewModel::tutupFormUlasan
        )
    }
}

@Composable
private fun IsiDetailTransaksi(
    detail: DetailTransaksi,
    uiState: DetailTransaksiUiState,
    isAdmin: Boolean,
    onPilihFoto: () -> Unit,
    onUbahStatus: (String) -> Unit,
    onBatal: () -> Unit,
    onBeriUlasan: (DetailSewa) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Ringkasan transaksi
        KartuBagian {
            Text(text = "Kode booking", style = MaterialTheme.typography.labelMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = detail.kodeBooking,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                ChipStatus(status = detail.statusTransaksi)
            }
            BarisInfo("Tanggal mulai", formatTanggal(detail.tanggalMulai))
            BarisInfo("Durasi", "${detail.durasiHari} hari")
            BarisInfo("Metode pembayaran", MetodePembayaran.label(detail.metodePembayaran))
            detail.createdAt?.let { BarisInfo("Diajukan", formatTanggal(it)) }
        }

        // Petunjuk untuk Penyewa sesuai status
        if (!isAdmin) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = petunjukPenyewa(detail.statusTransaksi, detail.metodePembayaran),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Data penyewa untuk Admin (mencocokkan KTP/KTM)
        if (isAdmin) {
            KartuBagian(judul = "Data Penyewa") {
                BarisInfo("Nama", detail.namaPenyewa)
                BarisInfo("Email", detail.emailPenyewa ?: "-")
                BarisInfo("No. telepon", detail.teleponPenyewa ?: "-")
                BarisInfo("Alamat", detail.alamatPenyewa ?: "-")
            }
        }

        // REQ-TRX-04: alat, jumlah unit, dan biaya
        KartuBagian(judul = "Alat Disewa") {
            detail.detail.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.namaAlat,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${item.jumlahUnit} unit × ${formatRupiah(item.hargaPerHari)} × ${detail.durasiHari} hari",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(text = formatRupiah(item.subtotal), style = MaterialTheme.typography.bodyMedium)
                }
                // REQ-REV-01: Penyewa memberi ulasan setelah transaksi Selesai
                if (!isAdmin &&
                    detail.statusTransaksi == StatusTransaksi.SELESAI &&
                    item.idProduk != null
                ) {
                    if (item.idProduk in uiState.sudahDiulas) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Sudah diulas",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    } else {
                        OutlinedButton(onClick = { onBeriUlasan(item) }) {
                            Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Beri Ulasan")
                        }
                    }
                }
            }
            HorizontalDivider()
            Row {
                Text(
                    text = "Total biaya",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatRupiah(detail.totalHarga),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // REQ-TRX-02, REQ-TRX-03, REQ-TRX-05: bukti transfer
        if (detail.metodePembayaran == MetodePembayaran.TRANSFER) {
            KartuBagian(judul = "Bukti Transfer") {
                // Info rekening tujuan transfer, khusus Penyewa saat Menunggu Pembayaran
                if (!isAdmin && detail.statusTransaksi == StatusTransaksi.MENUNGGU_PEMBAYARAN) {
                    InfoRekening(kodeBooking = detail.kodeBooking, totalHarga = detail.totalHarga)
                }
                val fileLokal = uiState.fileBukti
                when {
                    // Penyewa: dibaca dari filesDir (bukti_<kode_booking>)
                    fileLokal != null -> {
                        GambarBuktiLokal(fileLokal)
                        Text(
                            text = "Tersimpan di perangkat: ${fileLokal.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Admin: dibaca dari server lewat bukti_bayar_url
                    detail.buktiBayarUrl != null -> AsyncImage(
                        model = RetrofitClient.urlLengkap(detail.buktiBayarUrl),
                        contentDescription = "Bukti transfer",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    else -> Text(
                        text = "Belum ada bukti transfer",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Penyewa hanya bisa upload/ganti saat Menunggu Pembayaran
                if (!isAdmin && detail.statusTransaksi == StatusTransaksi.MENUNGGU_PEMBAYARAN) {
                    Text(
                        text = "Format JPG atau PNG, maksimal 2 MB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val sudahAdaBukti = fileLokal != null || detail.buktiBayarUrl != null
                    OutlinedButton(
                        onClick = onPilihFoto,
                        enabled = !uiState.isMemproses,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (uiState.isMemproses) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (sudahAdaBukti) "Ganti Bukti Transfer" else "Pilih Foto dari Galeri")
                        }
                    }
                }
            }
        }

        // REQ-TRX-05: aksi perubahan status oleh Admin sesuai Tabel 4
        if (isAdmin) {
            val pilihan = StatusTransaksi.statusBerikutnya(detail.statusTransaksi)
            if (pilihan.isNotEmpty()) {
                KartuBagian(judul = "Ubah Status") {
                    pilihan.forEach { status ->
                        if (status == StatusTransaksi.MENUNGGU_PEMBAYARAN) {
                            OutlinedButton(
                                onClick = { onUbahStatus(status) },
                                enabled = !uiState.isMemproses,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(labelAksi(status)) }
                        } else {
                            Button(
                                onClick = { onUbahStatus(status) },
                                enabled = !uiState.isMemproses,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(labelAksi(status)) }
                        }
                    }
                }
            }
        }

        // REQ-TRX-06: batal sebelum Sedang Disewa
        if (StatusTransaksi.bisaDibatalkan(detail.statusTransaksi)) {
            OutlinedButton(
                onClick = onBatal,
                enabled = !uiState.isMemproses,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Batalkan Transaksi") }
        }
    }
}

@Composable
private fun KartuBagian(
    judul: String? = null,
    isi: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (judul != null) {
                Text(
                    text = judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            isi()
        }
    }
}

@Composable
private fun BarisInfo(label: String, nilai: String) {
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

// REQ-TRX-02: menampilkan gambar yang dibaca dari file lokal
@Composable
private fun GambarBuktiLokal(file: File) {
    val context = LocalContext.current
    val diubah = file.lastModified()
    // Kunci cache memakai waktu ubah file supaya bukti yang diganti langsung tampil
    val request = remember(file.path, diubah) {
        ImageRequest.Builder(context)
            .data(file)
            .memoryCacheKey("${file.path}-$diubah")
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = "Bukti transfer",
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp)
            .clip(RoundedCornerShape(12.dp))
    )
}

private fun labelAksi(status: String): String = when (status) {
    StatusTransaksi.SIAP_DIAMBIL -> "Setujui Bukti Transfer"
    StatusTransaksi.MENUNGGU_PEMBAYARAN -> "Tolak Bukti Transfer"
    StatusTransaksi.SEDANG_DISEWA -> "Serahkan Alat"
    StatusTransaksi.SELESAI -> "Terima Pengembalian Alat"
    else -> StatusTransaksi.label(status)
}

// SRS Bab 6: ketentuan jaminan KTP/KTM saat serah terima dan pengembalian
private fun pesanKonfirmasi(status: String): String = when (status) {
    StatusTransaksi.SIAP_DIAMBIL ->
        "Bukti transfer sesuai. Status akan berubah menjadi Siap Diambil."
    StatusTransaksi.MENUNGGU_PEMBAYARAN ->
        "Bukti transfer tidak sesuai. Status kembali ke Menunggu Pembayaran agar penyewa mengunggah ulang."
    StatusTransaksi.SEDANG_DISEWA ->
        "Pastikan KTP/KTM fisik sudah dicocokkan dengan profil penyewa dan ditahan sebagai jaminan, " +
                "serta pembayaran sudah diterima untuk metode Bayar di Tempat. Status akan berubah menjadi Sedang Disewa."
    StatusTransaksi.SELESAI ->
        "Pastikan kelengkapan alat sudah diperiksa dan KTP/KTM sudah dikembalikan. " +
                "Status akan berubah menjadi Selesai dan stok alat bertambah kembali."
    else -> "Ubah status transaksi?"
}

private fun petunjukPenyewa(status: String, metode: String): String = when (status) {
    StatusTransaksi.MENUNGGU_PEMBAYARAN ->
        "Unggah foto bukti transfer agar pembayaran dapat diverifikasi Admin."
    StatusTransaksi.MENUNGGU_VERIFIKASI ->
        "Bukti transfer sedang diperiksa Admin."
    StatusTransaksi.SIAP_DIAMBIL -> if (metode == MetodePembayaran.BAYAR_DI_TEMPAT) {
        "Datang ke toko, tunjukkan kode booking, lakukan pembayaran, dan bawa KTP/KTM asli sebagai jaminan."
    } else {
        "Datang ke toko, tunjukkan kode booking, dan bawa KTP/KTM asli sebagai jaminan."
    }
    StatusTransaksi.SEDANG_DISEWA ->
        "Alat sedang Anda sewa. KTP/KTM dikembalikan saat alat dikembalikan."
    StatusTransaksi.SELESAI ->
        "Transaksi selesai. Silakan beri ulasan untuk alat yang Anda sewa."
    else -> ""
}