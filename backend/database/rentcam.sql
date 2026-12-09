-- =========================================================
-- Database RentCam (SRS v0.2) – 0258_RentCam
-- =========================================================
DROP DATABASE IF EXISTS rentcam_db;
CREATE DATABASE rentcam_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE rentcam_db;

-- ---------------------------------------------------------
-- 1. users
-- ---------------------------------------------------------
CREATE TABLE users (
  id_user        INT AUTO_INCREMENT PRIMARY KEY,
  nama_lengkap   VARCHAR(100) NOT NULL,
  email          VARCHAR(150) NOT NULL UNIQUE,
  password_hash  VARCHAR(255) NOT NULL,
  no_telepon     VARCHAR(20)  NOT NULL,
  alamat         VARCHAR(255) NULL,
  role           ENUM('ADMIN','PENYEWA') NOT NULL DEFAULT 'PENYEWA',
  status_akun    ENUM('AKTIF','NONAKTIF') NOT NULL DEFAULT 'AKTIF',
  created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 2. refresh_token
-- ---------------------------------------------------------
CREATE TABLE refresh_token (
  id_token    INT AUTO_INCREMENT PRIMARY KEY,
  id_user     INT NOT NULL,
  token       VARCHAR(512) NOT NULL UNIQUE,
  expires_at  DATETIME NOT NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_token_user FOREIGN KEY (id_user)
    REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 3. kategori_alat
-- ---------------------------------------------------------
CREATE TABLE kategori_alat (
  id_kategori    INT AUTO_INCREMENT PRIMARY KEY,
  nama_kategori  VARCHAR(50)  NOT NULL UNIQUE,
  deskripsi      VARCHAR(255) NOT NULL,
  created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 4. produk_alat
-- ---------------------------------------------------------
CREATE TABLE produk_alat (
  id_produk       INT AUTO_INCREMENT PRIMARY KEY,
  id_kategori     INT NOT NULL,
  nama_alat       VARCHAR(100) NOT NULL,
  merek           VARCHAR(50)  NOT NULL,
  spesifikasi     TEXT NULL,
  kelengkapan     TEXT NULL,
  harga_per_hari  INT NOT NULL,
  stok            INT NOT NULL DEFAULT 0,
  gambar_url      VARCHAR(255) NULL,
  created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_harga CHECK (harga_per_hari > 0),
  CONSTRAINT chk_stok  CHECK (stok >= 0),
  CONSTRAINT fk_produk_kategori FOREIGN KEY (id_kategori)
    REFERENCES kategori_alat(id_kategori) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 5. transaksi_sewa
-- ---------------------------------------------------------
CREATE TABLE transaksi_sewa (
  id_transaksi       INT AUTO_INCREMENT PRIMARY KEY,
  kode_booking       VARCHAR(20) NOT NULL UNIQUE,
  id_user            INT NOT NULL,
  tanggal_mulai      DATE NOT NULL,
  durasi_hari        INT NOT NULL,
  total_harga        INT NOT NULL,
  metode_pembayaran  ENUM('TRANSFER','BAYAR_DI_TEMPAT') NOT NULL,
  bukti_bayar_url    VARCHAR(255) NULL,
  status_transaksi   ENUM('MENUNGGU_PEMBAYARAN','MENUNGGU_VERIFIKASI',
                          'SIAP_DIAMBIL','SEDANG_DISEWA','SELESAI')
                     NOT NULL DEFAULT 'MENUNGGU_PEMBAYARAN',
  created_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_durasi CHECK (durasi_hari >= 1),
  CONSTRAINT fk_transaksi_user FOREIGN KEY (id_user)
    REFERENCES users(id_user) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 6. detail_sewa
-- ---------------------------------------------------------
CREATE TABLE detail_sewa (
  id_detail       INT AUTO_INCREMENT PRIMARY KEY,
  id_transaksi    INT NOT NULL,
  id_produk       INT NULL,
  nama_alat       VARCHAR(100) NOT NULL,
  jumlah_unit     INT NOT NULL,
  harga_per_hari  INT NOT NULL,
  subtotal        INT NOT NULL,
  CONSTRAINT chk_jumlah CHECK (jumlah_unit >= 1),
  CONSTRAINT fk_detail_transaksi FOREIGN KEY (id_transaksi)
    REFERENCES transaksi_sewa(id_transaksi) ON DELETE CASCADE,
  CONSTRAINT fk_detail_produk FOREIGN KEY (id_produk)
    REFERENCES produk_alat(id_produk) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 7. ulasan_alat
-- ---------------------------------------------------------
CREATE TABLE ulasan_alat (
  id_ulasan     INT AUTO_INCREMENT PRIMARY KEY,
  id_transaksi  INT NOT NULL,
  id_user       INT NOT NULL,
  id_produk     INT NOT NULL,
  rating        TINYINT NOT NULL,
  komentar      VARCHAR(500) NULL,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_rating CHECK (rating BETWEEN 1 AND 5),
  CONSTRAINT uq_ulasan UNIQUE (id_transaksi, id_produk),
  CONSTRAINT fk_ulasan_transaksi FOREIGN KEY (id_transaksi)
    REFERENCES transaksi_sewa(id_transaksi) ON DELETE CASCADE,
  CONSTRAINT fk_ulasan_user FOREIGN KEY (id_user)
    REFERENCES users(id_user) ON DELETE CASCADE,
  CONSTRAINT fk_ulasan_produk FOREIGN KEY (id_produk)
    REFERENCES produk_alat(id_produk) ON DELETE CASCADE
) ENGINE=InnoDB;

-- =========================================================
-- DATA AWAL (untuk testing)
-- Password kedua akun: admin123
-- =========================================================
INSERT INTO users (nama_lengkap, email, password_hash, no_telepon, alamat, role) VALUES
('Admin RentCam',  'admin@rentcam.com',   '$2b$10$gGJAt8.KbHXe3vg5sUr4leKlvolhigQlphudLBOUBHTBrEBXyUsqi', '081200000001', 'Toko RentCam, Yogyakarta', 'ADMIN'),
('Faiz Penyewa', 'faizpenyewa@rentcam.com', '$2b$10$gGJAt8.KbHXe3vg5sUr4leKlvolhigQlphudLBOUBHTBrEBXyUsqi', '083136925814', 'Bantul, Yogyakarta', 'PENYEWA');

INSERT INTO kategori_alat (nama_kategori, deskripsi) VALUES
('Kamera Mirrorless', 'Kamera mirrorless full frame dan APS-C'),
('Lensa',             'Lensa untuk berbagai mount kamera'),
('Lighting',          'Lampu studio dan lampu video'),
('Audio',             'Mikrofon dan perekam suara'),
('Gimbal',            'Stabilizer untuk kamera dan smartphone');

INSERT INTO produk_alat (id_kategori, nama_alat, merek, spesifikasi, kelengkapan, harga_per_hari, stok) VALUES
(1, 'Sony A7 III',           'Sony',  'Full frame 24MP, video 4K',   'Body, 2 baterai, charger, strap, tas', 250000, 3),
(1, 'Canon EOS M50 Mark II', 'Canon', 'APS-C 24MP, video 4K',        'Body, lensa kit 15-45mm, baterai, charger', 120000, 4),
(2, 'Sony FE 50mm f/1.8',    'Sony',  'Prime 50mm, mount E',         'Lensa, tutup depan & belakang', 60000, 2),
(3, 'Godox SL60W',           'Godox', 'LED 60W, 5600K',              'Lampu, reflector, adaptor', 75000, 2),
(4, 'Rode Wireless GO II',   'Rode',  'Clip-on wireless 2 channel',  '2 TX, 1 RX, kabel, pouch', 80000, 2),
(5, 'DJI RS 3 Mini',         'DJI',   'Gimbal 3-axis, payload 2kg',  'Gimbal, tripod mini, kabel, tas', 100000, 1);