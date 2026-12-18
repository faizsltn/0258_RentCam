# RentCam – 0258_RentCam

Aplikasi mobile manajemen operasional rental alat fotografi dan videografi.
Proyek Akhir Pengembangan Aplikasi Mobile - Semester 5 – Teknologi Informasi UMY.

**Nama:** Faiz Sulthon Daud Muhammad

**NIM:** 20240140258

**Repositori API (Backend):** https://github.com/faizsltn/0258_API_RentCam

## Teknologi
- Kotlin dan Jetpack Compose (Material 3, tanpa XML layout)
- Arsitektur MVVM dengan Navigation Compose dan Lifecycle ViewModel
- Retrofit dan OkHttp (Interceptor dan Authenticator untuk JWT)
- DataStore untuk menyimpan token
- Coil untuk memuat gambar
- Minimum SDK 26 (Android 8.0), target SDK 37

## Struktur Proyek
```
app/src/main/java/com/faizsltn/rentcam/
├── data/
│   ├── model/        # Data class request dan response
│   ├── remote/       # Retrofit, API service, interceptor
│   └── repository/   # Penghubung ViewModel dengan API
├── ui/
│   ├── components/   # Komponen UI yang dipakai ulang
│   ├── navigation/   # NavHost dan daftar rute
│   ├── screen/       # Halaman aplikasi
│   └── theme/        # Warna, tipografi, dan tema
└── viewmodel/        # State dan logika setiap halaman
```

## Cara Menjalankan
1. Jalankan backend terlebih dahulu sesuai panduan di repositori [0258_API_RentCam](https://github.com/faizsltn/0258_API_RentCam).
2. Clone repositori ini dan buka dengan Android Studio:
   ```
   git clone https://github.com/faizsltn/0258_RentCam.git
   ```
3. Tunggu Gradle sync selesai, lalu jalankan aplikasi di emulator atau perangkat Android 8.0 ke atas.
4. Pada emulator, aplikasi mengakses backend melalui alamat `http://10.0.2.2:3000/`.

## Status Fitur
| Fitur | Backend | Android |
|---|---|---|
| Autentikasi & Otorisasi (JWT) | ✅ | ⬜ |
| Dashboard Admin | ✅ | ⬜ |
| Manajemen Kategori Alat (CRUDS) | ✅ | ⬜ |
| Manajemen Produk Alat (CRUDS) | ✅ | ⬜ |
| Manajemen Transaksi Sewa & File Lokal (CRUDS) | ✅ | ⬜ |
| Manajemen Data Pengguna (CRUDS) | ✅ | ⬜ |
| Manajemen Ulasan & Rating (CRUDS) | ✅ | ⬜ |

## Progres Mingguan
Progres pengembangan backend tercatat pada repositori [0258_API_RentCam](https://github.com/faizsltn/0258_API_RentCam). Berikut linimasa pengembangan aplikasi Android berdasarkan riwayat git commit:

### Minggu 3 (19 Desember 2026)
- **Inisialisasi Proyek Android** (`17b018c`): Pembuatan proyek Kotlin dan Jetpack Compose dengan package `com.faizsltn.rentcam`, minimum SDK 26, dan target SDK 37 sesuai SRS.
- **Dependensi Library** (`f98b3d7`, `b0f0f34`, `5922c17`, `c35b54a`, `864a00c`, `fbfce3a`, `bfb1bc8`): Navigation Compose, Lifecycle ViewModel, Retrofit dengan Gson dan OkHttp, DataStore Preferences, serta Coil.
- **Konfigurasi Manifest** (`71fbae6`, `0e6419c`): Izin akses internet dan koneksi HTTP ke backend lokal.
- **Konfigurasi Android Studio** (`9e46749`, `c6be1df`, `6b33922`): Pengaturan VCS dan tampilan IDE.
- **Dokumentasi** (`e4c8e2d`): README repositori mobile.