package com.faizsltn.rentcam.ui.navigation

interface DestinasiNavigasi {
    val route: String
    val judul: String
}

// ===== Autentikasi =====
object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val judul = "Masuk"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val judul = "Daftar Akun"
}

// ===== Menu Admin =====
object DestinasiDashboard : DestinasiNavigasi {
    override val route = "dashboard"
    override val judul = "Dashboard"
}

object DestinasiAlat : DestinasiNavigasi {
    override val route = "alat"
    override val judul = "Alat"
}

object DestinasiPengguna : DestinasiNavigasi {
    override val route = "pengguna"
    override val judul = "Pengguna"
}

// ===== Menu Penyewa =====
object DestinasiKatalog : DestinasiNavigasi {
    override val route = "katalog"
    override val judul = "Katalog"
}

object DestinasiDaftarSewa : DestinasiNavigasi {
    override val route = "daftar_sewa"
    override val judul = "Daftar Sewa"
}

// ===== Menu bersama =====
object DestinasiTransaksi : DestinasiNavigasi {
    override val route = "transaksi"
    override val judul = "Transaksi"
}

object DestinasiProfil : DestinasiNavigasi {
    override val route = "profil"
    override val judul = "Profil"
}