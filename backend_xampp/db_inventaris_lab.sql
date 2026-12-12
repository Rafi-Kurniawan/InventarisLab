CREATE DATABASE IF NOT EXISTS db_inventaris_lab;
USE db_inventaris_lab;

CREATE TABLE IF NOT EXISTS alat_lab (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  nama_alat    VARCHAR(100) NOT NULL,
  tahun_beli   INT(4)       NOT NULL,
  jumlah_unit  INT          NOT NULL DEFAULT 0,
  foto_alat    VARCHAR(255) NOT NULL,
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Data contoh untuk demo
INSERT INTO alat_lab (nama_alat, tahun_beli, jumlah_unit, foto_alat) VALUES
('Mikroskop Binokuler', 2019, 5, 'contoh_mikroskop.jpg'),
('Multimeter Digital', 2021, 2, 'contoh_multimeter.jpg'),
('Osiloskop Digital', 2018, 0, 'contoh_osiloskop.jpg');
