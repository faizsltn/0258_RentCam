package com.faizsltn.rentcam.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.faizsltn.rentcam.viewmodel.FormUlasan

// Dialog beri/ubah ulasan: pilih bintang 1-5 dan komentar (REQ-REV-01, REQ-REV-03)
@Composable
fun DialogUlasan(
    form: FormUlasan,
    onRating: (Int) -> Unit,
    onKomentar: (String) -> Unit,
    onSimpan: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!form.isMenyimpan) onBatal() },
        title = { Text(if (form.idUlasan == null) "Beri ulasan" else "Ubah ulasan") },
        text = {
            Column {
                if (form.namaAlat.isNotBlank()) {
                    Text(
                        text = form.namaAlat,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    (1..5).forEach { bintang ->
                        IconButton(onClick = { onRating(bintang) }) {
                            Icon(
                                imageVector = if (bintang <= form.rating) Icons.Filled.Star else Icons.Filled.StarBorder,
                                contentDescription = "$bintang bintang",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                form.errorRating?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                KolomInput(
                    nilai = form.komentar,
                    onNilaiBerubah = onKomentar,
                    label = "Komentar (opsional)",
                    placeholder = "Ceritakan pengalaman menyewa alat ini",
                    pesanError = form.errorKomentar,
                    keteranganBantuan = "${form.komentar.length}/500",
                    minLines = 3
                )
                form.errorUmum?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSimpan, enabled = !form.isMenyimpan) {
                if (form.isMenyimpan) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !form.isMenyimpan) { Text("Batal") }
        }
    )
}