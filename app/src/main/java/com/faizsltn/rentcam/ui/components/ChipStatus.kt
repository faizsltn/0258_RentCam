package com.faizsltn.rentcam.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.faizsltn.rentcam.data.model.StatusTransaksi

// Label status transaksi berwarna (SRS 4.1: chip status)
@Composable
fun ChipStatus(status: String, modifier: Modifier = Modifier) {
    val warna = warnaStatus(status)
    Surface(
        color = warna.copy(alpha = 0.15f),
        contentColor = warna,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = StatusTransaksi.label(status),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
