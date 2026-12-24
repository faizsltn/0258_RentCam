package com.faizsltn.rentcam.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

// Dialog konfirmasi sebelum aksi destruktif (NFR-SAFE-01)
@Composable
fun DialogKonfirmasi(
    judul: String,
    pesan: String,
    teksKonfirmasi: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = { Text(pesan) },
        confirmButton = {
            TextButton(onClick = onKonfirmasi) {
                Text(teksKonfirmasi, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text("Batal") }
        }
    )
}