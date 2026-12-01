-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Waktu pembuatan: 01 Des 2026 pada 06.32
-- Versi server: 8.4.7
-- Versi PHP: 8.3.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Basis data: `db_salon`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `booking`
--

DROP TABLE IF EXISTS `booking`;
CREATE TABLE IF NOT EXISTS `booking` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_pelanggan` int NOT NULL,
  `id_pegawai` int NOT NULL,
  `waktu_mulai` datetime NOT NULL,
  `waktu_selesai` datetime NOT NULL,
  `status` enum('MENUNGGU','SEDANG_DILAYANI','SELESAI') COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'MENUNGGU',
  `total_biaya` decimal(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `id_pelanggan` (`id_pelanggan`),
  KEY `idx_jadwal_pegawai` (`id_pegawai`,`waktu_mulai`,`waktu_selesai`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `booking`
--

INSERT INTO `booking` (`id`, `id_pelanggan`, `id_pegawai`, `waktu_mulai`, `waktu_selesai`, `status`, `total_biaya`) VALUES
(1, 2, 1, '2026-11-29 15:00:00', '2026-11-29 15:30:00', 'SELESAI', 35000.00),
(2, 2, 1, '2026-11-29 15:00:00', '2026-11-29 16:30:00', 'SELESAI', 110000.00),
(3, 2, 1, '2026-11-29 16:30:00', '2026-11-29 17:00:00', 'SELESAI', 35000.00);

-- --------------------------------------------------------

--
-- Struktur dari tabel `booking_layanan`
--

DROP TABLE IF EXISTS `booking_layanan`;
CREATE TABLE IF NOT EXISTS `booking_layanan` (
  `id_booking` int NOT NULL,
  `id_layanan` int NOT NULL,
  `harga_saat_booking` decimal(12,2) NOT NULL,
  PRIMARY KEY (`id_booking`,`id_layanan`),
  KEY `id_layanan` (`id_layanan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `booking_layanan`
--

INSERT INTO `booking_layanan` (`id_booking`, `id_layanan`, `harga_saat_booking`) VALUES
(1, 2, 35000.00),
(2, 2, 35000.00),
(2, 3, 75000.00),
(3, 2, 35000.00);

-- --------------------------------------------------------

--
-- Struktur dari tabel `layanan`
--

DROP TABLE IF EXISTS `layanan`;
CREATE TABLE IF NOT EXISTS `layanan` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `harga` decimal(12,2) NOT NULL,
  `estimasi_menit` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `layanan`
--

INSERT INTO `layanan` (`id`, `nama`, `harga`, `estimasi_menit`) VALUES
(2, 'Hair Cut', 35000.00, 30),
(3, 'Creambath', 75000.00, 60),
(4, 'Hair Coloring', 150000.00, 120),
(5, 'Hair Spa', 100000.00, 60),
(6, 'Facial', 85000.00, 60),
(7, 'Manicure', 50000.00, 45),
(8, 'Pedicure', 60000.00, 45),
(9, 'Smoothing', 250000.00, 180);

-- --------------------------------------------------------

--
-- Struktur dari tabel `pegawai`
--

DROP TABLE IF EXISTS `pegawai`;
CREATE TABLE IF NOT EXISTS `pegawai` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `spesialisasi` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `pegawai`
--

INSERT INTO `pegawai` (`id`, `nama`, `spesialisasi`) VALUES
(1, 'Andi Saputra', 'Hair Stylist'),
(2, 'Dewi Lestari', 'Nail Art'),
(3, 'Siti Amelia', 'Hair Colorist'),
(4, 'Rina Wulandari', 'Beauty Therapist'),
(5, 'Bayu Pratama', 'Hair Spa');

-- --------------------------------------------------------

--
-- Struktur dari tabel `pelanggan`
--

DROP TABLE IF EXISTS `pelanggan`;
CREATE TABLE IF NOT EXISTS `pelanggan` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `no_hp` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `pelanggan`
--

INSERT INTO `pelanggan` (`id`, `nama`, `no_hp`) VALUES
(2, 'Fajar Ramadhan', '081234567801'),
(3, 'Agus Gantenk', '081234567802'),
(4, 'Putri Maharani', '081234567890'),
(5, 'Nadia Salsabila', '085712345603'),
(6, 'Rizky Firmansyah', '082134567804'),
(7, 'Citra Anggraini', '081398765405'),
(8, 'Dimas Prasetyo', '087812345606'),
(9, 'Maya Kusuma', '081211223307'),
(10, 'Bella Safitri', '085233445508'),
(11, 'Hendra Wijaya', '081322334409');

-- --------------------------------------------------------

--
-- Struktur dari tabel `pembayaran`
--

DROP TABLE IF EXISTS `pembayaran`;
CREATE TABLE IF NOT EXISTS `pembayaran` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_booking` int NOT NULL,
  `metode` enum('CASH','QRIS') COLLATE utf8mb4_general_ci NOT NULL,
  `jumlah_bayar` decimal(12,2) NOT NULL,
  `kembalian` decimal(12,2) NOT NULL DEFAULT '0.00',
  `waktu_bayar` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `id_booking` (`id_booking`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `pembayaran`
--

INSERT INTO `pembayaran` (`id`, `id_booking`, `metode`, `jumlah_bayar`, `kembalian`, `waktu_bayar`) VALUES
(1, 1, 'QRIS', 35000.00, 0.00, '2026-11-29 14:29:53'),
(2, 2, 'CASH', 120000.00, 10000.00, '2026-11-29 14:35:59'),
(3, 3, 'QRIS', 35000.00, 0.00, '2026-11-29 14:46:00');

-- --------------------------------------------------------

--
-- Struktur dari tabel `pengguna`
--

DROP TABLE IF EXISTS `pengguna`;
CREATE TABLE IF NOT EXISTS `pengguna` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `password` char(64) COLLATE utf8mb4_general_ci NOT NULL,
  `nama` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `role` enum('ADMIN','STAFF') COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `pengguna`
--

INSERT INTO `pengguna` (`id`, `username`, `password`, `nama`, `role`) VALUES
(1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Admin Salon', 'ADMIN'),
(2, 'staff', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6', 'Staff Salon', 'STAFF');

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `booking`
--
ALTER TABLE `booking`
  ADD CONSTRAINT `booking_ibfk_1` FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan` (`id`),
  ADD CONSTRAINT `booking_ibfk_2` FOREIGN KEY (`id_pegawai`) REFERENCES `pegawai` (`id`);

--
-- Ketidakleluasaan untuk tabel `booking_layanan`
--
ALTER TABLE `booking_layanan`
  ADD CONSTRAINT `booking_layanan_ibfk_1` FOREIGN KEY (`id_booking`) REFERENCES `booking` (`id`),
  ADD CONSTRAINT `booking_layanan_ibfk_2` FOREIGN KEY (`id_layanan`) REFERENCES `layanan` (`id`);

--
-- Ketidakleluasaan untuk tabel `pembayaran`
--
ALTER TABLE `pembayaran`
  ADD CONSTRAINT `pembayaran_ibfk_1` FOREIGN KEY (`id_booking`) REFERENCES `booking` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
