package com.faizsltn.rentcam.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Rekening tujuan transfer toko (contoh fiktif untuk simulasi)
private const val NAMA_BANK = "Bank BCA"
private const val NOMOR_REKENING = "8730415926"
private const val ATAS_NAMA = "RentCam Yogyakarta"

// Informasi tujuan transfer untuk Penyewa yang memilih metode Transfer
@Composable
fun InfoRekening(
    kodeBooking: String,
    totalHarga: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Transfer ke rekening berikut",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            BarisRekening("Bank", NAMA_BANK)
            // Nomor rekening bisa ditekan lama untuk disalin
            SelectionContainer {
                BarisRekening("No. rekening", NOMOR_REKENING)
            }
            BarisRekening("Atas nama", ATAS_NAMA)
            BarisRekening("Nominal", formatRupiah(totalHarga))
            Text(
                text = "Tulis kode booking $kodeBooking di berita transfer, lalu unggah foto bukti transfer di bawah ini.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun BarisRekening(label: String, nilai: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}