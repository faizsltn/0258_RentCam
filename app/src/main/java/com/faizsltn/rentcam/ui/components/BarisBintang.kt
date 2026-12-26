package com.faizsltn.rentcam.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

// Lima bintang sesuai nilai rating 1-5 (SRS 3.7)
@Composable
fun BarisBintang(
    rating: Double,
    modifier: Modifier = Modifier,
    ukuran: Dp = 18.dp
) {
    val penuh = rating.roundToInt()
    Row(modifier = modifier) {
        repeat(5) { i ->
            Icon(
                imageVector = if (i < penuh) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(ukuran)
            )
        }
    }
}