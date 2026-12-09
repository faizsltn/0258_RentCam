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
  
  // Refresh token berlaku 7 hari dan disimpan di tabel refresh_token (REQ-AUTH-03)
  async function buatRefreshToken(user) {
    const hari = Number(process.env.REFRESH_TOKEN_EXPIRES_DAYS);
    const token = jwt.sign(
      { id_user: user.id_user },
      process.env.JWT_REFRESH_SECRET,
      { expiresIn: `${hari}d`, jwtid: crypto.randomUUID() }
    );
    const expiresAt = new Date(Date.now() + hari * 24 * 60 * 60 * 1000);
  
    await db.query(
      'INSERT INTO refresh_token (id_user, token, expires_at) VALUES (?, ?, ?)',
      [user.id_user, token, expiresAt]
    );
    return token;
  }
  
  // POST /auth/register
  async function register(req, res) {
    const body = req.body || {};
    const data = {
      nama_lengkap: String(body.nama_lengkap ?? '').trim(),
      email: String(body.email ?? '').trim().toLowerCase(),
      no_telepon: String(body.no_telepon ?? '').trim(),
      alamat: String(body.alamat ?? '').trim(),
      password: String(body.password ?? '')
    };
  
    const pesan = validasiDataAkun(data);
    if (pesan) return res.status(400).json({ message: pesan });
  
    const [ada] = await db.query('SELECT id_user FROM users WHERE email = ?', [data.email]);
    if (ada.length > 0) return res.status(409).json({ message: 'Email sudah digunakan' });
  
    const hash = await bcrypt.hash(data.password, 10);
    await db.query(
      'INSERT INTO users (nama_lengkap, email, password_hash, no_telepon, alamat) VALUES (?, ?, ?, ?, ?)',
      [data.nama_lengkap, data.email, hash, data.no_telepon, data.alamat || null]
    );
  
    res.status(201).json({ message: 'Registrasi berhasil, silakan login' });
  }
  
  // POST /auth/login
  async function login(req, res) {
    const body = req.body || {};
    const email = String(body.email ?? '').trim().toLowerCase();
    const password = String(body.password ?? '');
  
    if (!email || !password) {
      return res.status(400).json({ message: 'Email dan password wajib diisi' });
    }
  
    const [rows] = await db.query('SELECT * FROM users WHERE email = ?', [email]);
    const user = rows[0];
  
    if (!user || !(await bcrypt.compare(password, user.password_hash))) {
      return res.status(401).json({ message: 'Email atau password salah' });
    }
    // Akun NONAKTIF tidak dapat login (REQ-AUTH-02, NFR-SEC-04)
    if (user.status_akun === 'NONAKTIF') {
      return res.status(403).json({ message: 'Akun Anda dinonaktifkan, silakan hubungi Admin' });
    }
  
    const access_token = buatAccessToken(user);
    const refresh_token = await buatRefreshToken(user);
  
    // password_hash tidak pernah dikirim (NFR-SEC-02)
    res.json({
      message: 'Login berhasil',
      access_token,
      refresh_token,
      user: {
        id_user: user.id_user,
        nama_lengkap: user.nama_lengkap,
        email: user.email,
        no_telepon: user.no_telepon,
        alamat: user.alamat,
        role: user.role
      }
    });
  }
  
  // POST /auth/refresh
  async function refresh(req, res) {
    const refresh_token = (req.body || {}).refresh_token;
    if (!refresh_token) {
      return res.status(401).json({ message: 'Refresh token tidak ditemukan' });
    }
  
    try {
      jwt.verify(refresh_token, process.env.JWT_REFRESH_SECRET);
    } catch (err) {
      await db.query('DELETE FROM refresh_token WHERE token = ?', [refresh_token]);
      return res.status(401).json({ message: 'Refresh token tidak valid atau kedaluwarsa' });
    }
  
    const [rows] = await db.query(
      `SELECT u.id_user, u.role, u.status_akun
       FROM refresh_token rt
       JOIN users u ON u.id_user = rt.id_user
       WHERE rt.token = ? AND rt.expires_at > NOW()`,
      [refresh_token]
    );
    const user = rows[0];
  
    if (!user) {
      return res.status(401).json({ message: 'Refresh token tidak valid atau kedaluwarsa' });
    }
    if (user.status_akun === 'NONAKTIF') {
      await db.query('DELETE FROM refresh_token WHERE id_user = ?', [user.id_user]);
      return res.status(401).json({ message: 'Akun Anda dinonaktifkan, silakan hubungi Admin' });
    }
  
    res.json({ message: 'Access token diperbarui', access_token: buatAccessToken(user) });
  }
  
  // POST /auth/logout (REQ-AUTH-06)
  async function logout(req, res) {
    const refresh_token = (req.body || {}).refresh_token;
  
    if (refresh_token) {
      await db.query('DELETE FROM refresh_token WHERE token = ? AND id_user = ?', [refresh_token, req.user.id_user]);
    } else {
      await db.query('DELETE FROM refresh_token WHERE id_user = ?', [req.user.id_user]);
    }
  
    res.json({ message: 'Logout berhasil' });
  }
  
  module.exports = { register, login, refresh, logout, validasiDataAkun };