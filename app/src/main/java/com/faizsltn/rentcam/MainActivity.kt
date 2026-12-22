package com.faizsltn.rentcam

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.faizsltn.rentcam.ui.navigation.RentCamApp
import com.faizsltn.rentcam.ui.theme.RentCamTheme

class MainActivity : ComponentActivity() {

    // Android 17 (API 37): akses ke jaringan lokal wajib izin runtime
    private val izinJaringanLokal = "android.permission.ACCESS_LOCAL_NETWORK"

    private val mintaIzinJaringanLokal =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(this, izinJaringanLokal) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            mintaIzinJaringanLokal.launch(izinJaringanLokal)
        }

        setContent {
            RentCamTheme {
                RentCamApp()
            }
        }
    }
}