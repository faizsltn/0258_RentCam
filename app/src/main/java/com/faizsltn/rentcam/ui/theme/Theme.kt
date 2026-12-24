package com.faizsltn.rentcam.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Mode terang: latar krem, tombol hitam, aksen oranye
private val SkemaTerang = lightColorScheme(
    primary = Hitam,
    onPrimary = Krem,
    primaryContainer = KremTua,
    onPrimaryContainer = Hitam,
    secondary = Oranye,
    onSecondary = Putih,
    secondaryContainer = OranyeMuda,
    onSecondaryContainer = OranyeTua,
    tertiary = Oranye,
    onTertiary = Putih,
    background = Krem,
    onBackground = Hitam,
    surface = Krem,
    onSurface = Hitam,
    surfaceVariant = KremTua,
    onSurfaceVariant = AbuTeks,
    surfaceContainerLowest = Putih,
    surfaceContainerLow = Putih,
    surfaceContainer = KremMuda,
    surfaceContainerHigh = KremTua,
    surfaceContainerHighest = KremTua,
    outline = GarisTerang,
    outlineVariant = GarisHalus
)

// Mode gelap: latar arang, tombol krem, aksen oranye
private val SkemaGelap = darkColorScheme(
    primary = KremGelap,
    onPrimary = Hitam,
    primaryContainer = ArangTerang,
    onPrimaryContainer = KremGelap,
    secondary = OranyeTerang,
    onSecondary = Hitam,
    secondaryContainer = OranyeGelap,
    onSecondaryContainer = OranyeMuda,
    tertiary = OranyeTerang,
    onTertiary = Hitam,
    background = Arang,
    onBackground = KremGelap,
    surface = Arang,
    onSurface = KremGelap,
    surfaceVariant = ArangTerang,
    onSurfaceVariant = AbuTeksGelap,
    surfaceContainerLowest = Arang,
    surfaceContainerLow = ArangKartu,
    surfaceContainer = ArangKartu,
    surfaceContainerHigh = ArangTerang,
    surfaceContainerHighest = ArangTerang,
    outline = GarisGelap,
    outlineVariant = ArangTerang
)
