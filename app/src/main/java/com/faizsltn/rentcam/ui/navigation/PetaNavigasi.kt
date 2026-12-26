package com.faizsltn.rentcam.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.faizsltn.rentcam.ui.components.HalamanSegera
import com.faizsltn.rentcam.ui.screen.HalamanLogin
import com.faizsltn.rentcam.ui.screen.HalamanProfil
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel
import com.faizsltn.rentcam.viewmodel.SesiViewModel
import com.faizsltn.rentcam.viewmodel.StatusSesi
import com.faizsltn.rentcam.ui.screen.HalamanRegister
import com.faizsltn.rentcam.ui.screen.HalamanAlat
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.faizsltn.rentcam.ui.screen.HalamanDetailAlat
import com.faizsltn.rentcam.ui.screen.HalamanFormProduk
import com.faizsltn.rentcam.ui.screen.HalamanKatalog

data class MenuNavigasi(val destinasi: DestinasiNavigasi, val ikon: ImageVector)

// SRS 4.1: menu Penyewa
private val menuPenyewa = listOf(
    MenuNavigasi(DestinasiKatalog, Icons.Filled.PhotoCamera),
    MenuNavigasi(DestinasiDaftarSewa, Icons.Filled.ShoppingCart),
    MenuNavigasi(DestinasiTransaksi, Icons.AutoMirrored.Filled.ReceiptLong),
    MenuNavigasi(DestinasiProfil, Icons.Filled.Person)
)

// SRS 4.1: menu Admin
private val menuAdmin = listOf(
    MenuNavigasi(DestinasiDashboard, Icons.Filled.Dashboard),
    MenuNavigasi(DestinasiAlat, Icons.Filled.Inventory),
    MenuNavigasi(DestinasiTransaksi, Icons.AutoMirrored.Filled.ReceiptLong),
    MenuNavigasi(DestinasiPengguna, Icons.Filled.Group),
    MenuNavigasi(DestinasiProfil, Icons.Filled.Person)
)

@Composable
fun RentCamApp(
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by sesiViewModel.statusSesi.collectAsStateWithLifecycle()

    when (val status = statusSesi) {
        StatusSesi.Memuat -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }

        StatusSesi.BelumLogin -> HostNavigasiAuth()

        is StatusSesi.SudahLogin -> HostNavigasiUtama(
            role = status.role,
            namaLengkap = status.namaLengkap,
            onLogout = sesiViewModel::logout
        )
    }
}

// Halaman sebelum login
@Composable
fun HostNavigasiAuth(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = DestinasiLogin.route) {
        composable(DestinasiLogin.route) {
            HalamanLogin(onDaftarClick = { navController.navigate(DestinasiRegister.route) })
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(onKembali = { navController.popBackStack() })
        }
    }
}

// Halaman setelah login, bottom navigation sesuai role (REQ-AUTH-05)
@Composable
fun HostNavigasiUtama(
    role: String,
    namaLengkap: String,
    onLogout: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val menu = if (role == "ADMIN") menuAdmin else menuPenyewa
    val backStackEntry by navController.currentBackStackEntryAsState()
    val ruteAktif = backStackEntry?.destination?.route
    val tampilkanBottomBar = ruteAktif == null || menu.any { it.destinasi.route == ruteAktif }

    Scaffold(
        bottomBar = {
            if (tampilkanBottomBar) {
                NavigationBar {
                    menu.forEach { item ->
                        NavigationBarItem(
                            selected = ruteAktif == item.destinasi.route,
                            onClick = {
                                navController.navigate(item.destinasi.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.ikon, contentDescription = item.destinasi.judul) },
                            label = { Text(item.destinasi.judul) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // Admin mulai dari Dashboard, Penyewa mulai dari Katalog (SRS 3.1.2)
        NavHost(
            navController = navController,
            startDestination = menu.first().destinasi.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(DestinasiDashboard.route) { HalamanSegera(DestinasiDashboard.judul) }
            composable(DestinasiAlat.route) {
                HalamanAlat(
                    onProdukDipilih = { id -> navController.navigate("${DestinasiDetailAlat.route}/$id") },
                    onTambahProduk = { navController.navigate(DestinasiFormProduk.route) },
                    onUbahProduk = { id ->
                        navController.navigate("${DestinasiFormProduk.route}?${DestinasiFormProduk.idProdukArg}=$id")
                    }
                )
            }
            composable(DestinasiPengguna.route) { HalamanSegera(DestinasiPengguna.judul) }
            composable(DestinasiKatalog.route) {
                HalamanKatalog(
                    onProdukDipilih = { id -> navController.navigate("${DestinasiDetailAlat.route}/$id") }
                )
            }
            composable(DestinasiDaftarSewa.route) { HalamanSegera(DestinasiDaftarSewa.judul) }
            composable(DestinasiTransaksi.route) { HalamanSegera(DestinasiTransaksi.judul) }
            composable(DestinasiProfil.route) {
                HalamanProfil(namaLengkap = namaLengkap, role = role, onLogout = onLogout)
            }
                // REQ-PRD-02: Detail Alat (Admin dan Penyewa)
                composable(
                    route = DestinasiDetailAlat.routeDenganArgumen,
                    arguments = listOf(navArgument(DestinasiDetailAlat.idProdukArg) { type = NavType.IntType })
                ) {
                    HalamanDetailAlat(
                        isAdmin = role == "ADMIN",
                        onKembali = { navController.popBackStack() },
                        onUbah = { id ->
                            navController.navigate("${DestinasiFormProduk.route}?${DestinasiFormProduk.idProdukArg}=$id")
                        }
                    )
                }
                // REQ-PRD-01 dan REQ-PRD-03: Form tambah/ubah produk (Admin)
                composable(
                    route = DestinasiFormProduk.routeDenganArgumen,
                    arguments = listOf(navArgument(DestinasiFormProduk.idProdukArg) {
                        type = NavType.IntType
                        defaultValue = 0
                    })
                ) {
                    HalamanFormProduk(onKembali = { navController.popBackStack() })
                }
        }
    }
}