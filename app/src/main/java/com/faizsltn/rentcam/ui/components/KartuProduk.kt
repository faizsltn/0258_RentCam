package com.faizsltn.rentcam.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.faizsltn.rentcam.data.model.Produk

// Kartu produk: nama, kategori, harga per hari, stok (REQ-PRD-02)
@Composable
fun KartuProduk(
    produk: Produk,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        GambarAlat(
            gambarUrl = produk.gambarUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = produk.namaKategori,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = produk.namaAlat,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${formatRupiah(produk.hargaPerHari)}/hari",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (produk.stok > 0) "Stok: ${produk.stok}" else "Stok habis",
                style = MaterialTheme.typography.labelMedium,
                color = if (produk.stok > 0) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
        // Ikon ubah dan hapus khusus Admin (REQ-PRD-03, REQ-PRD-04)
        if (isAdmin) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onUbah) {
                    Icon(Icons.Filled.Edit, contentDescription = "Ubah produk")
                }
                IconButton(onClick = onHapus) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus produk",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}