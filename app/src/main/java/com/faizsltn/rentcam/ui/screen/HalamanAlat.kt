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
import com.faizsltn.rentcam.ui.components.HalamanSegera

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanAlat(
    onProdukDipilih: (Int) -> Unit,
    onTambahProduk: () -> Unit,
    onUbahProduk: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var tabTerpilih by rememberSaveable { mutableIntStateOf(0) }
    val daftarTab = listOf("Kategori", "Produk")

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Kelola Alat",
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
            0 -> HalamanKategori(isAdmin = true)
            else -> HalamanProduk(
                isAdmin = true,
                onProdukDipilih = onProdukDipilih,
                onTambah = onTambahProduk,
                onUbah = onUbahProduk
            )
        }
    }
}