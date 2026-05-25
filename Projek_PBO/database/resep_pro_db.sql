-- =====================================================
-- DATABASE: Aplikasi Manajemen Resep Makanan Pro
-- Jalankan di phpMyAdmin (http://localhost/phpmyadmin)
-- =====================================================

CREATE DATABASE IF NOT EXISTS resep_pro_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE resep_pro_db;

-- ----------------
-- Tabel: kategori
-- ----------------
CREATE TABLE IF NOT EXISTS kategori (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(100) NOT NULL
);

-- ----------------
-- Tabel: resep
-- ----------------
CREATE TABLE IF NOT EXISTS resep (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nama_resep  VARCHAR(200) NOT NULL,
    porsi       INT          NOT NULL DEFAULT 1,
    id_kategori INT,
    FOREIGN KEY (id_kategori) REFERENCES kategori(id) ON DELETE SET NULL
);

-- ----------------
-- Tabel: detail_resep
-- ----------------
CREATE TABLE IF NOT EXISTS detail_resep (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    id_resep   INT          NOT NULL,
    nama_bahan VARCHAR(150) NOT NULL,
    jumlah     DOUBLE       NOT NULL DEFAULT 0,
    satuan     VARCHAR(50)  NOT NULL,
    FOREIGN KEY (id_resep) REFERENCES resep(id) ON DELETE CASCADE
);

-- =====================
-- Data contoh
-- =====================
INSERT INTO kategori (nama_kategori) VALUES
('Makanan Utama'),
('Makanan Ringan'),
('Minuman'),
('Dessert');

INSERT INTO resep (nama_resep, porsi, id_kategori) VALUES
('Nasi Goreng Spesial', 2, 1),
('Ayam Goreng Crispy',  4, 1),
('Es Teh Manis',        2, 3);

-- Bahan Nasi Goreng (id_resep = 1)
INSERT INTO detail_resep (id_resep, nama_bahan, jumlah, satuan) VALUES
(1, 'Nasi Putih',    2,   'piring'),
(1, 'Telur Ayam',    2,   'butir'),
(1, 'Bawang Putih',  3,   'siung'),
(1, 'Kecap Manis',   2,   'sdm'),
(1, 'Minyak Goreng', 3,   'sdm');

-- Bahan Ayam Goreng (id_resep = 2)
INSERT INTO detail_resep (id_resep, nama_bahan, jumlah, satuan) VALUES
(2, 'Ayam Potong',   1000, 'gram'),
(2, 'Tepung Terigu', 200,  'gram'),
(2, 'Garam',         10,   'gram'),
(2, 'Merica',        5,    'gram'),
(2, 'Minyak Goreng', 500,  'ml');

-- Bahan Es Teh (id_resep = 3)
INSERT INTO detail_resep (id_resep, nama_bahan, jumlah, satuan) VALUES
(3, 'Teh Celup',   2,   'kantong'),
(3, 'Air Panas',   500, 'ml'),
(3, 'Gula Pasir',  4,   'sdm'),
(3, 'Es Batu',     200, 'gram');
