const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const crypto = require('crypto');
const db = require('../config/db');

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const TELEPON_REGEX = /^[0-9]{10,15}$/;

// Validasi data akun (REQ-AUTH-01), dipakai juga saat Admin menambah akun (REQ-USR-01)
function validasiDataAkun({ nama_lengkap, email, no_telepon, alamat, password }) {
  if (!nama_lengkap) return 'Nama lengkap wajib diisi';
  if (nama_lengkap.length > 100) return 'Nama lengkap maksimal 100 karakter';
  if (!EMAIL_REGEX.test(email)) return 'Format email tidak valid';
  if (email.length > 150) return 'Email maksimal 150 karakter';
  if (!TELEPON_REGEX.test(no_telepon)) return 'Nomor telepon harus 10–15 digit angka';
  if (alamat && alamat.length > 255) return 'Alamat maksimal 255 karakter';
  if (password.length < 6) return 'Password minimal 6 karakter';
  return null;
}

// Access token berlaku 15 menit (REQ-AUTH-03)
function buatAccessToken(user) {
    return jwt.sign(
      { id_user: user.id_user, role: user.role },
      process.env.JWT_ACCESS_SECRET,
      { expiresIn: process.env.ACCESS_TOKEN_EXPIRES }
    );
  }
  