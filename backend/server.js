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
