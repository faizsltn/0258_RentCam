const jwt = require('jsonwebtoken');

// Memeriksa access token pada header Authorization: Bearer <token> (NFR-SEC-01)
function verifikasiToken(req, res, next) {
    const header = req.headers.authorization || '';
    const [tipe, token] = header.split(' ');
  
    if (tipe !== 'Bearer' || !token) {
      return res.status(401).json({ message: 'Token tidak ditemukan, silakan login' });
    }
  
    try {
      const data = jwt.verify(token, process.env.JWT_ACCESS_SECRET);
      req.user = { id_user: data.id_user, role: data.role };
      next();
    } catch (err) {
      return res.status(401).json({ message: 'Token tidak valid atau kedaluwarsa' });
    }
  }
  
  // Membatasi akses berdasarkan role (REQ-AUTH-05, NFR-SEC-03)
  function izinkanRole(...roles) {
    return (req, res, next) => {
      if (!roles.includes(req.user.role)) {
        return res.status(403).json({ message: 'Anda tidak memiliki akses ke fitur ini' });
      }
      next();
    };
  }
  
  module.exports = { verifikasiToken, izinkanRole };