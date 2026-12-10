-- =====================================================
-- MusicCollab database
-- Run this whole file once in MySQL Workbench (or mysql CLI)
-- =====================================================

CREATE DATABASE IF NOT EXISTS music_platform
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE music_platform;

-- ---------- USERS ----------
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,          -- SHA-256 hash
    role ENUM('ADMIN', 'MUSICIAN') NOT NULL DEFAULT 'MUSICIAN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------- PROJECTS ----------
CREATE TABLE IF NOT EXISTS projects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    owner_id INT NOT NULL,
    deadline DATE NULL,
    status ENUM('ACTIVE', 'COMPLETED', 'ON_HOLD') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ---------- PROJECT COLLABORATORS ----------
CREATE TABLE IF NOT EXISTS project_collaborators (
    project_id INT NOT NULL,
    user_id INT NOT NULL,
    PRIMARY KEY (project_id, user_id),
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ---------- MUSIC FILES ----------
CREATE TABLE IF NOT EXISTS music_files (
    id INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT NOT NULL,
    uploader_id INT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    comments TEXT,
    status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (uploader_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ---------- PORTFOLIO ----------
CREATE TABLE IF NOT EXISTS portfolio_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    musician_id INT NOT NULL,
    type ENUM('SONG', 'ALBUM') NOT NULL DEFAULT 'SONG',
    title VARCHAR(150) NOT NULL,
    genre VARCHAR(80),
    release_year INT,
    description TEXT,
    FOREIGN KEY (musician_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ---------- SYSTEM SETTINGS ----------
CREATE TABLE IF NOT EXISTS system_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(255) NOT NULL
);

INSERT INTO system_settings (setting_key, setting_value) VALUES
    ('platform_name', 'MusicCollab'),
    ('registration_open', 'true'),
    ('max_upload_mb', '25'),
    ('auto_approve_uploads', 'false')
ON DUPLICATE KEY UPDATE setting_value = setting_value;

-- ---------- ACTIVITY LOG ----------
CREATE TABLE IF NOT EXISTS activity_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NULL,
    message VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- ---------- DEFAULT ADMIN ACCOUNT ----------
-- Email:    admin@musiccollab.com
-- Password: admin123   (stored as SHA-256 hash)
INSERT INTO users (name, email, password, role) VALUES
    ('Administrator', 'admin@musiccollab.com',
     '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
     'ADMIN')
ON DUPLICATE KEY UPDATE email = email;
