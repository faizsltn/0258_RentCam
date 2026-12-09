const express = require('express');
const router = express.Router();
const authController = require('../controllers/authController');
const { verifikasiToken } = require('../middleware/auth');

router.post('/register', authController.register);
router.post('/login', authController.login);
router.post('/refresh', authController.refresh);
router.post('/logout', verifikasiToken, authController.logout);

module.exports = router;