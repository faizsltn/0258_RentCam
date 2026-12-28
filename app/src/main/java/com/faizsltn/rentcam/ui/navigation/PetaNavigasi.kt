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
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.faizsltn.rentcam.ui.screen.HalamanAlat
import com.faizsltn.rentcam.ui.screen.HalamanDaftarSewa
import com.faizsltn.rentcam.ui.screen.HalamanDashboard
import com.faizsltn.rentcam.ui.screen.HalamanDetailAlat
import com.faizsltn.rentcam.ui.screen.HalamanDetailTransaksi
import com.faizsltn.rentcam.ui.screen.HalamanFormProduk
import com.faizsltn.rentcam.ui.screen.HalamanKatalog
import com.faizsltn.rentcam.ui.screen.HalamanLogin
import com.faizsltn.rentcam.ui.screen.HalamanPengguna
import com.faizsltn.rentcam.ui.screen.HalamanProfil
import com.faizsltn.rentcam.ui.screen.HalamanRegister
import com.faizsltn.rentcam.ui.screen.HalamanTransaksi
import com.faizsltn.rentcam.viewmodel.DaftarSewaViewModel
import com.faizsltn.rentcam.viewmodel.PenyediaViewModel
import com.faizsltn.rentcam.viewmodel.SesiViewModel
import com.faizsltn.rentcam.viewmodel.StatusSesi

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
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory),
    daftarSewaViewModel: DaftarSewaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by sesiViewModel.statusSesi.collectAsStateWithLifecycle()

    // Daftar Sewa dikosongkan saat keluar akun supaya tidak terbawa ke akun lain
    LaunchedEffect(statusSesi) {
        if (statusSesi == StatusSesi.BelumLogin) daftarSewaViewModel.kosongkan()
    }

    when (val status = statusSesi) {
        StatusSesi.Memuat -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }

        StatusSesi.BelumLogin -> HostNavigasiAuth()

        is StatusSesi.SudahLogin -> HostNavigasiUtama(
            role = status.role,
            onLogout = sesiViewModel::logout,
            daftarSewaViewModel = daftarSewaViewModel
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
    onLogout: () -> Unit,
    daftarSewaViewModel: DaftarSewaViewModel,
    navController: NavHostController = rememberNavController()
) {
    val menu = if (role == "ADMIN") menuAdmin else menuPenyewa
    val backStackEntry by navController.currentBackStackEntryAsState()
    val ruteAktif = backStackEntry?.destination?.route
    val daftarSewa by daftarSewaViewModel.uiState.collectAsStateWithLifecycle()

    // REQ-DSB-04: status yang dipilih dari kartu Dashboard
    var statusDariDashboard by rememberSaveable { mutableStateOf<String?>(null) }

    // Bottom bar hanya tampil di halaman menu utama, disembunyikan di Detail dan Form
    val tampilkanBottomBar = ruteAktif == null || menu.any { it.destinasi.route == ruteAktif }

    // Pindah menu seperti menekan item bottom navigation
    fun bukaMenu(rute: String) {
        navController.navigate(rute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (tampilkanBottomBar) {
                NavigationBar {
                    menu.forEach { item ->
                        NavigationBarItem(
                            selected = ruteAktif == item.destinasi.route,
                            onClick = { bukaMenu(item.destinasi.route) },
                            icon = {
                                val jumlah = daftarSewa.daftarItem.size
                                // Badge jumlah alat di Daftar Sewa
                                if (item.destinasi == DestinasiDaftarSewa && jumlah > 0) {
                                    BadgedBox(badge = { Badge { Text("$jumlah") } }) {
                                        Icon(item.ikon, contentDescription = item.destinasi.judul)
                                    }
                                } else {
                                    Icon(item.ikon, contentDescription = item.destinasi.judul)
                                }
                            },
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
            // SRS 3.2: Dashboard Admin
            composable(DestinasiDashboard.route) {
                HalamanDashboard(
                    onStatusDipilih = { status ->
                        statusDariDashboard = status
                        bukaMenu(DestinasiTransaksi.route)
                    },
                    onProdukDipilih = { id -> navController.navigate("${DestinasiDetailAlat.route}/$id") }
                )
            }
            composable(DestinasiAlat.route) {
                HalamanAlat(
                    onProdukDipilih = { id -> navController.navigate("${DestinasiDetailAlat.route}/$id") },
                    onTambahProduk = { navController.navigate(DestinasiFormProduk.route) },
                    onUbahProduk = { id ->
                        navController.navigate("${DestinasiFormProduk.route}?${DestinasiFormProduk.idProdukArg}=$id")
                    }
                )
            }
            // SRS 3.6: Kelola Pengguna (Admin)
            composable(DestinasiPengguna.route) { HalamanPengguna() }
            composable(DestinasiKatalog.route) {
                HalamanKatalog(
                    onProdukDipilih = { id -> navController.navigate("${DestinasiDetailAlat.route}/$id") }
                )
            }
            // REQ-TRX-01: Daftar Sewa Penyewa
            composable(DestinasiDaftarSewa.route) {
                HalamanDaftarSewa(
                    viewModel = daftarSewaViewModel,
                    onBukaKatalog = { bukaMenu(DestinasiKatalog.route) },
                    onLihatTransaksi = { bukaMenu(DestinasiTransaksi.route) }
                )
            }
            // REQ-TRX-04: riwayat transaksi (Admin semua, Penyewa miliknya)
            composable(DestinasiTransaksi.route) {
                HalamanTransaksi(
                    isAdmin = role == "ADMIN",
                    onTransaksiDipilih = { id ->
                        navController.navigate("${DestinasiDetailTransaksi.route}/$id")
                    },
                    statusAwal = statusDariDashboard,
                    onStatusAwalDipakai = { statusDariDashboard = null }
                )
            }
            // REQ-USR-02 dan REQ-USR-03: profil pribadi
            composable(DestinasiProfil.route) {
                HalamanProfil(onLogout = onLogout)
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
                    },
                    // Tombol Tambah ke Daftar Sewa khusus Penyewa
                    onTambahKeDaftarSewa = if (role == "ADMIN") null else daftarSewaViewModel::tambahAlat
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
            // REQ-TRX-02 s.d. REQ-TRX-06: detail transaksi
            composable(
                route = DestinasiDetailTransaksi.routeDenganArgumen,
                arguments = listOf(navArgument(DestinasiDetailTransaksi.idTransaksiArg) { type = NavType.IntType })
            ) {
                HalamanDetailTransaksi(
                    isAdmin = role == "ADMIN",
                    onKembali = { navController.popBackStack() }
                )
            }
        }
    }
}