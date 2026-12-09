require('dotenv').config();
const express = require('express');
const cors = require('cors');
const path = require('path');
const db = require('./config/db');

const app = express();

app.use(cors());
app.use(express.json());

// Folder file bukti transfer (SRS 4.4)
app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

// Cek server
app.get('/', (req, res) => {
    res.json({ message: 'RentCam API berjalan' });
  });
  
  // Endpoint tidak ditemukan
  app.use((req, res) => {
    res.status(404).json({ message: 'Endpoint tidak ditemukan' });
  });
  
  // Penanganan galat umum, format {"message": "..."} (SRS 4.4)
  app.use((err, req, res, next) => {
    console.error(err);
    res.status(err.status || 500).json({ message: err.message || 'Terjadi kesalahan pada server' });
  });
  
  const PORT = process.env.PORT || 3000;
  
  app.listen(PORT, async () => {
    console.log(`Server RentCam berjalan di http://localhost:${PORT}`);
    try {
      await db.query('SELECT 1');
      console.log(`Terhubung ke database ${process.env.DB_NAME}`);
    } catch (err) {
      console.error('Gagal terhubung ke database:', err.message);
    }
  });