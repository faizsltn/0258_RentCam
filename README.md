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

### Minggu 4 (22 Desember 2026)
- **Model Autentikasi** (`98332d0`, `3fac621`, `c82a13c`, `39ca9be`, `251132d`, `66b26ef`, `847da4b`): Data class request dan response untuk login, registrasi, refresh token, dan pesan umum dari API.
- **ApiService dan Penanganan Galat** (`3c6e3a0`, `97a5884`): Endpoint autentikasi Retrofit serta pembacaan pesan galat `{"message": "..."}` dari backend.
- **Interceptor dan Authenticator JWT** (`bd6a038`, `ce8737c`, `5304b20`, `6dd4bee`): Penyisipan header Bearer token dan pembaruan access token otomatis saat respons 401.
- **Konfigurasi Retrofit** (`51518cc`, `a63e277`, `61f5d62`): Base URL backend, logging, timeout OkHttp, dan pembentuk URL file dari server.
- **SessionManager DataStore** (`c87fea3`, `2821095`, `a1ee72b`, `4289981`): Penyimpanan access token, refresh token, dan role pengguna di DataStore.
- **AuthRepository** (`cf68b09`, `7b9ea8d`, `0022fb6`, `8081bc4`, `4c03ad9`): Fungsi login, registrasi, dan logout yang menghapus refresh token di server dan perangkat.
- **ContainerApp dan Application** (`efe1d7a`, `fda5b96`, `29c95ef`, `0657b40`): Wadah dependensi aplikasi dan kelas `AplikasiRentCam`.
- **ViewModel Sesi dan Login** (`e06f6ba`, `36ce8bd`, `d85de72`, `ee24016`, `a7ae5a4`, `bd0b9bf`, `f25254e`, `d98b34b`): Pemantauan status sesi dengan StateFlow, validasi input login, dan factory `PenyediaViewModel`.
- **Navigasi per Role** (`04a3ced`, `cd85e5a`, `9e04bc8`, `a9d518f`, `87ac3f0`, `2eb7cd5`, `27b63e7`, `99698bb`, `248dbe3`): Destinasi navigasi, bottom navigation khusus Admin dan Penyewa, serta pengalihan otomatis ke Login saat sesi berakhir.
- **Halaman Login dan Profil** (`546e3e6`, `1eab7a6`, `a9ee8e0`, `572dcfc`): Form login dengan validasi inline dan Snackbar, serta tombol Keluar dengan dialog konfirmasi.
- **Izin Jaringan Lokal Android 17** (`eb7efa2`, `d3329b3`): Izin `ACCESS_LOCAL_NETWORK` agar aplikasi dapat terhubung ke backend lokal pada target SDK 37.