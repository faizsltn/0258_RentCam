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
   git clone https://github.com/faizsltn/0258_RentCam.git
3. Tunggu Gradle sync selesai, lalu jalankan aplikasi di emulator atau perangkat Android 8.0 ke atas.
4. Pada emulator, aplikasi mengakses backend melalui alamat `http://10.0.2.2:3000/`.

## Status Fitur
| Fitur | Backend | Android |
|---|---|---|
| Autentikasi & Otorisasi (JWT) | ✅ | ✅ |
| Dashboard Admin | ✅ | ✅ |
| Manajemen Kategori Alat (CRUDS) | ✅ | ✅ |
| Manajemen Produk Alat (CRUDS) | ✅ | ✅ |
| Manajemen Transaksi Sewa & File Lokal (CRUDS) | ✅ | ✅ |
| Manajemen Data Pengguna (CRUDS) | ✅ | ✅ |
| Manajemen Ulasan & Rating (CRUDS) | ✅ | ✅ |

## Progres Pengembangan
Progres pengembangan backend tercatat pada repositori [0258_API_RentCam](https://github.com/faizsltn/0258_API_RentCam). Berikut linimasa pengembangan aplikasi Android berdasarkan riwayat git commit:

### 19 Desember 2026 (Minggu 3)
- **Inisialisasi Proyek Android** (`17b018c`): Pembuatan proyek Kotlin dan Jetpack Compose dengan package `com.faizsltn.rentcam`, minimum SDK 26, dan target SDK 37 sesuai SRS.
- **Dependensi Library** (`f98b3d7`, `b0f0f34`, `5922c17`, `c35b54a`, `864a00c`, `fbfce3a`, `bfb1bc8`): Navigation Compose, Lifecycle ViewModel, Retrofit dengan Gson dan OkHttp, DataStore Preferences, serta Coil.
- **Konfigurasi Manifest** (`71fbae6`, `0e6419c`): Izin akses internet dan koneksi HTTP ke backend lokal.
- **Konfigurasi Android Studio** (`9e46749`, `c6be1df`, `6b33922`): Pengaturan VCS dan tampilan IDE.
- **Dokumentasi** (`e4c8e2d`): README repositori mobile.

### 22 Desember 2026 (Minggu 4)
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

### 25 Desember 2026 (Minggu 4)
- **Tema Aplikasi** (`10ac1d9`, `220c1c4`, `a3fb694`, `5257963`, `1fd55f4`): Palet warna krem, hitam, dan oranye untuk mode terang dan gelap, bentuk sudut komponen, serta `RentCamTheme` berbasis Material 3.
- **Komponen KolomInput** (`20960e8`, `5b64b23`): Kolom input dengan validasi inline, teks bantuan, dan tombol tampilkan password.
- **Halaman Registrasi** (`c620a1a`, `03f4c6a`, `1eded53`, `e917f63`): Form registrasi Penyewa dengan validasi sesuai REQ-AUTH-01 dan dialog registrasi berhasil.
- **Respons API dan Helper panggilApi** (`3a5c870`, `fdb823a`): Model generik `DaftarResponse` dan `DataResponse`, serta pengubah respons Retrofit menjadi `Result` dengan penanganan galat koneksi.
- **Data dan Repository Kategori** (`4680310`, `8e64123`, `3ea28c6`, `4915240`, `ac9c06c`): Model kategori, endpoint CRUD kategori, dan `KategoriRepository`.
- **Komponen PesanKosong dan DialogKonfirmasi** (`167bc05`, `fdfa867`): Tampilan data kosong atau gagal dimuat, serta dialog konfirmasi sebelum menghapus.
- **KategoriViewModel** (`0124c5b`, `a51174a`, `beb4f00`, `b1f74c1`, `b22b5a2`): State halaman kategori dengan StateFlow, pencarian dengan jeda, validasi form, dan hapus kategori.
- **Halaman Kategori** (`d7bebfa`, `dd6d217`, `a15f4cd`, `0e321d4`, `bba8709`): Daftar kategori beserta jumlah produk, pencarian, serta dialog tambah, ubah, dan hapus khusus Admin.
- **Halaman Kelola Alat** (`11022f9`, `c239bd1`): Menu Alat Admin dengan tab Kategori dan Produk.
- **Dokumentasi** (`bad0d2a`): Pembaruan status fitur autentikasi di README.

### 26 Desember 2026 (Minggu 4)
- **Model Produk dan Ulasan** (`dd4fadf`, `49bb08b`, `9bf7289`, `d2491f1`): Data class katalog produk, detail alat beserta rating dan ulasan, body request produk, serta data ulasan.
- **Endpoint dan Repository Produk** (`60ec8c8`, `55e55b7`, `5a4f91c`, `a9b666d`): Endpoint CRUD produk pada ApiService, `ProdukRepository`, dan pendaftarannya di ContainerApp.
- **ProdukViewModel** (`f88868f`, `3183009`, `1a59202`, `cdbe578`, `f19b7c1`): State katalog dengan StateFlow, pencarian dengan jeda, filter kategori, dan hapus produk dengan konfirmasi.
- **DetailProdukViewModel** (`0110e1c`, `7f88595`, `c38f5c4`): Pengambilan id produk dari argumen navigasi serta pemuatan detail, rating, dan ulasan alat.
- **FormProdukViewModel** (`9833478`, `cfed109`, `2b27e3c`, `ad3d6c8`, `0c7070e`, `68164d2`): Form tambah dan ubah produk dengan validasi sesuai REQ-PRD-01, serta pendaftaran ViewModel produk di `PenyediaViewModel`.
- **Komponen Produk** (`a3cb3d7`, `4726953`, `60b4a80`, `e1d0fcd`): Format Rupiah, gambar alat dengan ikon default, bintang rating, dan kartu produk.
- **Halaman Produk dan Katalog** (`7a88cd5`, `b09f244`, `997d386`, `6b42df2`): Grid produk dengan pencarian dan chip filter kategori, serta menu Katalog Penyewa dengan tab Alat dan Kategori.
- **Halaman Detail Alat** (`103992b`, `42dc0a6`, `9d11876`): Informasi harga, stok, spesifikasi, kelengkapan, rata-rata rating, dan daftar ulasan.
- **Halaman Form Produk** (`ee2f3e6`, `22be19a`): Form tambah dan ubah produk dengan dropdown kategori dan pratinjau gambar.
- **Navigasi Produk** (`8b7d4ce`, `71405ed`, `cd1932f`): Rute Detail Alat dan Form Produk dengan argumen `idProduk`, serta tab Produk pada menu Alat Admin.
- **Dokumentasi** (`cf1b2cc`, `4da7350`): Perubahan format progres README menjadi per tanggal serta pembaruan status fitur kategori dan produk.
- **Model dan Endpoint Transaksi** (`70fdb71`, `f567ef9`, `8e9aaa1`, `f78982b`): Konstanta status dan metode pembayaran sesuai alur Tabel 4, model transaksi dan detail sewa, serta endpoint transaksi termasuk unggah bukti multipart.
- **Repository Transaksi dan File Lokal** (`93dc71a`, `a1366c1`, `54b36b0`): `TransaksiRepository` serta `PenyimpananBukti` untuk menyalin, membaca, dan menghapus bukti transfer di `filesDir` dengan nama `bukti_<kode_booking>` (REQ-TRX-02).
- **ViewModel Transaksi** (`a064919`, `ad99a22`, `290138a`, `c2dd782`, `048e394`, `6a68e14`, `6c35d11`, `910d470`): Daftar Sewa dengan validasi tanggal, durasi, dan stok; riwayat transaksi dengan pencarian dan filter status; serta detail transaksi untuk unggah bukti, ubah status, dan pembatalan.

### 27 Desember 2026 (Minggu 4)
- **Format Tanggal** (`af43f31`): Fungsi penampil tanggal dalam format Indonesia.
- **Halaman Daftar Sewa** (`5ae952f`, `1c40145`, `521ae1a`, `9d7a639`, `10cd234`, `6cc00c8`): Keranjang sewa dengan pengatur jumlah unit sesuai stok, kalender tanggal mulai, durasi, metode pembayaran, ringkasan biaya, informasi jaminan KTP/KTM, dan dialog kode booking (REQ-TRX-01).
- **Tombol Tambah ke Daftar Sewa** (`bab3ef9`): Tombol khusus Penyewa pada halaman Detail Alat.

### 28 Desember 2026 (Minggu 4)
- **Navigasi Daftar Sewa** (`1d580d4`): Badge jumlah alat pada menu Daftar Sewa dan pengosongan Daftar Sewa otomatis saat logout.
- **Chip Status Transaksi** (`864a766`, `e1f7dcd`): Label status berwarna untuk setiap status transaksi.
- **Halaman Transaksi** (`15ddfa9`, `3047a11`, `2540718`, `00ad2d5`, `e796a60`): Riwayat transaksi (Penyewa miliknya, Admin seluruhnya) dengan pencarian kode booking atau nama alat dan filter status (REQ-TRX-04, REQ-TRX-07).
- **Halaman Detail Transaksi** (`fd31c94`, `487ca3d`, `8785bf3`, `2347f3c`, `44dd0cc`, `4935811`, `0beb880`, `3b1a452`, `65b2651`, `7231c66`, `1e72403`, `989fedc`, `2cc9c05`): Rincian alat dan biaya, unggah bukti transfer melalui Photo Picker yang dibaca kembali dari file lokal, perubahan status oleh Admin dengan pengingat jaminan KTP/KTM, serta pembatalan transaksi (REQ-TRX-02 s.d. REQ-TRX-06).
- **Data dan Repository Pengguna** (`2c659d3`, `5cfaee8`, `733e52a`, `1a948d3`, `c0ead29`, `8c21d23`, `4a0b3e1`, `65a8757`, `8ef76bf`, `806366a`): Model pengguna, endpoint profil dan kelola akun, serta `PenggunaRepository`.
- **ViewModel Profil dan Pengguna** (`f9baa67`, `75c3eb1`, `e60b575`, `e6f2d1f`, `f8bc959`, `53839f8`, `caf3d5f`, `838abe0`, `12c228b`): Ubah profil dengan validasi, serta tambah akun, ubah status akun, hapus akun, dan pencarian pengguna oleh Admin.
- **Halaman Profil** (`4f91e83`, `48aa7bd`, `25d952b`, `4acb111`, `9fe97c9`): Data akun yang sedang login dan form ubah nama, telepon, serta alamat (REQ-USR-02, REQ-USR-03).
- **Halaman Kelola Pengguna** (`22ec0a9`, `2879a39`, `60534c4`, `5fce4f6`, `83e6634`): Daftar akun beserta role dan status, saklar aktif/nonaktif, hapus akun dengan konfirmasi, dan dialog tambah akun Admin atau Penyewa (REQ-USR-01 s.d. REQ-USR-05).

### 29 Desember 2026 (Minggu 5)
- **Data dan Repository Ulasan** (`0188b4b`, `2f656e2`, `ba31b7b`, `a25b4d5`, `3cbd40e`): Request tambah dan ubah ulasan, endpoint ulasan, serta `UlasanRepository`.
- **ViewModel Ulasan** (`abafcc7`, `f70bcc6`, `f5872da`, `70a73a6`, `fa86a59`, `672f4d6`): Validasi rating dan komentar, pencarian komentar, filter jumlah bintang, ubah dan hapus ulasan, serta pengecekan alat yang sudah diulas pada transaksi.
- **Tampilan Ulasan** (`df8a5c9`, `cf5c110`, `25cb6ea`): Dialog pilihan bintang dan komentar, pencarian dan filter ulasan di Detail Alat, serta tombol Beri Ulasan pada transaksi Selesai (REQ-REV-01 s.d. REQ-REV-05).
- **Data dan ViewModel Dashboard** (`90f6ebf`, `585d1b5`, `83779de`, `4910f38`, `9e2deac`, `d9c0851`, `444fbb6`, `d27fefa`, `c5041b2`): Model ringkasan dashboard, `DashboardRepository`, dan `DashboardViewModel`.
- **Halaman Dashboard** (`5b5ba97`, `f81429e`, `1982b79`, `d370b0e`, `e89ffc9`, `dab9f61`): Kartu jumlah transaksi per status yang membuka halaman Transaksi dengan filter terkait, total unit sedang disewa, dan daftar stok menipis atau habis (REQ-DSB-01 s.d. REQ-DSB-04).
- **Perbaikan dan Penyempurnaan** (`806e35a`, `5c298ae`, `7e53108`, `f2e7860`): Dropdown kategori pada Form Produk memakai `ExposedDropdownMenuBox` Material 3, pemuatan ulang jumlah produk per kategori setiap halaman tampil, serta informasi rekening tujuan transfer pada detail transaksi Penyewa.
- **Validasi Nama Lengkap** (`191b34e`, `6791632`, `af63af1`): Nama lengkap pada form registrasi, ubah profil, dan tambah akun oleh Admin hanya boleh berisi huruf, spasi, titik, dan petik.
- **Perapian Kode** (`7e8847c`, `386703b`): Penghapusan komponen `HalamanSegera` yang sudah tidak dipakai serta pembaruan komentar pada `TransaksiViewModel`.