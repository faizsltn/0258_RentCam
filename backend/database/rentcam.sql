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
