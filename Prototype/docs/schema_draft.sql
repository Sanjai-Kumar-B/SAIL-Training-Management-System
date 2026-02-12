-- Database Schema Draft
-- Target: SQLite (for prototype) or PostgreSQL
-- Based on standard specific requirements for high-speed data entry

CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'operator',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE import_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    filename VARCHAR(255),
    record_count INT,
    status VARCHAR(50),
    imported_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Placeholder for FoxPro equivalents
-- CREATE TABLE legacy_data (...);
