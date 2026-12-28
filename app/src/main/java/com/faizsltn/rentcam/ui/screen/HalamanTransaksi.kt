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

@Composable
fun HalamanTransaksi(
    isAdmin: Boolean,
    onTransaksiDipilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
