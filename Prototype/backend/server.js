const express = require('express');
const cors = require('cors');
const sqlite3 = require('sqlite3').verbose();
const app = express();
const PORT = process.env.PORT || 3001;

// Middleware
app.use(cors());
app.use(express.json());

// Database Setup (SQLite for Prototype speed)
const db = new sqlite3.Database('./sail.db', (err) => {
  if (err) {
    console.error('Database opening error: ', err);
  } else {
    console.log('Connected to SAIL SQLite database.');
  }
});

// Routes
app.get('/', (req, res) => {
  res.json({ message: 'SAIL Backend Running' });
});

// Start Server
app.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});
