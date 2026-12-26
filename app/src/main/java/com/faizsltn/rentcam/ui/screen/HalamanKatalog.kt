package com.faizsltn.rentcam.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel
import com.faizsltn.rentcam.viewmodel.ProdukViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKatalog(
    onProdukDipilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    produkViewModel: ProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tabTerpilih by rememberSaveable { mutableIntStateOf(0) }
    val daftarTab = listOf("Alat", "Kategori")

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Katalog Alat",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
        )
        PrimaryTabRow(selectedTabIndex = tabTerpilih) {
            daftarTab.forEachIndexed { indeks, judul ->
                Tab(
                    selected = tabTerpilih == indeks,
                    onClick = { tabTerpilih = indeks },
                    text = { Text(judul) }
                )
            }
        }
        when (tabTerpilih) {
            // REQ-PRD-02: katalog alat dalam bentuk kartu
            0 -> HalamanProduk(
                isAdmin = false,
                onProdukDipilih = onProdukDipilih,
                viewModel = produkViewModel
            )
            // REQ-KAT-02: Penyewa melihat daftar kategori (tanpa ubah/hapus)
            else -> HalamanKategori(
                isAdmin = false,
                onKategoriDipilih = { kategori ->
                    if (produkViewModel.uiState.value.idKategoriTerpilih != kategori.idKategori) {
                        produkViewModel.pilihKategori(kategori.idKategori)
                    }
                    tabTerpilih = 0
                }
            )
        }
    }
}