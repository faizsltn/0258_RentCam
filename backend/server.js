require('dotenv').config();
const express = require('express');
const cors = require('cors');
const path = require('path');
const db = require('./config/db');
const authRoutes = require('./routes/authRoutes');

const app = express();

app.use(cors());
app.use(express.json());

// Folder file bukti transfer (SRS 4.4)
app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

// Cek server
app.get('/', (req, res) => {
    res.json({ message: 'RentCam API berjalan' });
  });
  
  // Routes
  app.use('/auth', authRoutes);
  
  // Endpoint tidak ditemukan
  app.use((req, res) => {
    res.status(404).json({ message: 'Endpoint tidak ditemukan' });
  });
  
  // Penanganan galat umum, format {"message": "..."} (SRS 4.4)
  app.use((err, req, res, next) => {
    console.error(err);
    const status = err.status || 500;
    const message = status === 500 ? 'Terjadi kesalahan pada server' : err.message;
    res.status(status).json({ message });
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