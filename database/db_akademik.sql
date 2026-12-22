-- Database aplikasi Data Mata Kuliah (UAS Pemrograman Berorientasi Objek)
-- Struktur tabel sama dengan dump asli (phpMyAdmin, 21 Jan 2026).
-- Baris INSERT di bawah adalah DATA CONTOH FIKTIF untuk uji coba, bukan kurikulum resmi.

CREATE DATABASE IF NOT EXISTS `db_akademik` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `db_akademik`;

DROP TABLE IF EXISTS `matakuliah`;
CREATE TABLE `matakuliah` (
  `kode_mk` varchar(10) NOT NULL,
  `nama_mk` varchar(100) NOT NULL,
  `sks` int NOT NULL,
  `semester` int NOT NULL,
  PRIMARY KEY (`kode_mk`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `matakuliah` (`kode_mk`, `nama_mk`, `sks`, `semester`) VALUES
('CTH101', 'Algoritma dan Pemrograman', 3, 1),
('CTH102', 'Pengantar Sistem Informasi', 2, 1),
('CTH201', 'Basis Data', 3, 2),
('CTH202', 'Struktur Data', 3, 2),
('CTH301', 'Pemrograman Berorientasi Objek', 3, 3),
('CTH302', 'Analisis dan Perancangan Sistem', 3, 3),
('CTH401', 'Rekayasa Perangkat Lunak', 3, 4),
('CTH402', 'Pemrograman Web', 3, 4);
