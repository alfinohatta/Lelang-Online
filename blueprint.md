UJI KOMPETENSI KEAHLIAN
TAHUN PELAJARAN 2019/2020

SOAL PRAKTIK KEJURUAN

Satuan Pendidikan	:	Sekolah Menengah Kejuruan
Kompetensi Keahlian	:	Rekayasa Perangkat Lunak
Kode				:	2136
Alokasi Waktu		:	16 Jam
Bentuk Soal		:	Penugasan Perorangan
Judul Tugas		:	Sistem Lelang Online


I. 	PETUNJUK UMUM

1.	Periksalah dengan teliti dokumen soal ujian praktik.
2.	Baca dan pahami maksud soal agar tidak terjadi kesalahan pekerjaan.
3.	Bekerjalah dengan memperhatikan jadwal dengan alur pengerjaan.
4.	Peralatan utama dan bahan telah disediakan sesuai dengan kebutuhan.
5.	Dalam bekerja selalu memperhatikan keselamatan kerja.

II.	DAFTAR PERALATAN

No.	Nama
Alat/Komponen/Bahan	Spesifikasi Minimal
1	2	3
	Alat	
1.	Komputer (PC/Laptop) yang difungsikan sebagai server	-	Prosesor : Dual Core 2,4 GHz (2,93GHz untuk yang memilih platform mobile)
-	RAM : 2 GB (4GB untuk yang memilih platform mobile)
-	Keyboard
-	Mouse
-	Monitor
2.	Komputer (PC/Laptop) yang difungsikan sebagai client	-	Prosesor : Dual Core 2,4 GHz (2,93GHz untuk yang memilih platform mobile)
-	RAM : 2 GB (4GB untuk yang memilih platform mobile)
-	Keyboard
-	Mouse
-	Monitor
3.	Mobile Device	-	Mendukung Android
4.	Jaringan Komputer	-	Menghubungkan komputer server-client dan/atau mobile device
	Komponen	
1.	Sistem Operasi	-	OS (Propietary/Linux)
2.	Aplikasi tools pemrograman	-	IDE/Text Editor 
3.	Bahasa pemrograman	-	C++/C#/VB.Net/Java/PHP/Javascript
4.	Aplikasi server basis data	-	Database Server
5.	Aplikasi Pendukung	-	Web Server 
-	Image Editor 
-	Reporting Application 
-	Aplikasi pengolah kata
	Bahan	
1.	Data-data referensi
-	Data User
-	Data Masyarakat
-	Data Barang Lelang	Rekaan sendiri
2	ATK dan CD	Sesuai Kebutuhan

III.	SOAL/TUGAS

Judul Tugas	: Sistem Lelang Online
Langkah Kerja	:
1.	Lakukan instalasi dan pengaturan software tools pemrograman
2.	Interpretasikan spesifikasi program yang diberikan
a.	Aplikasi berbasis sistem client-server
b.	Aplikasi dapat dibuat berbasis desktop, web atau perangkat bergerak
c.	Aplikasi menggunakan pembagian privilege dengan tingkatan (administrator, petugas, masyarakat)
3.	Buatlah Desain User Interface  
a.	Fitur minimal dan pembagian privilege dalam aplikasi
Fitur	administrator	petugas	masyarakat
Login 	X	X	X
Logout	X	X	X
Registrasi	X		X
Pendataan Barang	X	X	
Penawaran			X
Membuka dan Menutup Lelang		X	
Generate Laporan	X	X	

b.	Desain dibuat dengan memperhatikan estetika dan user friendly
c.	Form pelaporan dibuat sekomunikatif mungkin 
d.	Terapkan pemrograman berbasis obyek (object oriented programming)
4.	Hubungkan Aplikasi dengan Basis Data
a.	Pilih dan instal aplikasi server basis data yang diinginkan
b.	Buat basis data dengan PDM sebagai berikut :

 
Keterangan :
Desain basis data diatas adalah basis data dasar, peserta ujian dapat menambah tabel / field sesuai kebutuhan berdasarkan kreativitas agar Aplikasi yang dibuat dapat berfungsi secara maksimal.

c.	Terapkan stored procedure
d.	Hubungkan aplikasi dengan basis data
i.	Lakukan Debugging
a.	Lakukan ujicoba real-time
b.	Pastikan langkah-langkah dalam pendeteksian kesalahan dilakukan dengan benar
c.	Pastikan seluruh fitur berfungsi dengan baik

ii.	Buatlah Dokumentasi dan Manual Singkat Penggunaan Aplikasi
a.	Buatlah dokumentasi fitur-fitur dalam aplikasi (user manual)
b.	Buatlah dokumentasi pengembangan aplikasi

Catatan 	: 	efisiensi baris program, kreativitas, atau inovasi akan dinilai lebih oleh penguji



“SELAMAT & SUKSES”

---

# 1. SYSTEM LOGIC OVERVIEW

This is **NOT marketplace-style** (no sellers).
This is **institution-controlled auction**:

**Flow**

Petugas creates item → Opens auction → Users bid → Trigger updates price → Petugas closes auction → Winner = last bidder.

Android App ↔ REST PHP ↔ MySQL
DB trigger handles price updates.

Real-time = simulated via refresh.

---

# 2. ACTOR MODEL (BASED ON DB)

| Actor             | DB Table              | Authority      |
| ----------------- | --------------------- | -------------- |
| Masyarakat (User) | tb_masyarakat         | Bid only       |
| Petugas           | tb_petugas            | Manage auction |
| Admin             | tb_petugas + tb_level | Full control   |

🚫 Seller role DOES NOT EXIST in your system.

---

# 3. FEATURE SET (REALISTIC)

| Feature              | Supported? | Table            |
| -------------------- | ---------- | ---------------- |
| User Register        | ✅          | tb_masyarakat    |
| User Login           | ✅          | tb_masyarakat    |
| View Auctions        | ✅          | tb_lelang        |
| View Item Detail     | ✅          | tb_barang        |
| Place Bid            | ✅          | history_lelang   |
| Bid History          | ✅          | history_lelang   |
| Auction Status       | ✅          | tb_lelang.status |
| Auction Price Update | ✅ Trigger  | tb_lelang        |
| Admin Login          | ✅          | tb_petugas       |
| Create Item          | ✅ (admin)  | tb_barang        |
| Open/Close Auction   | ✅          | tb_lelang        |

❌ No payments
❌ No seller system
❌ No chat
❌ No auto winner logic (must infer)

---

# 4. DATABASE ENTITY ROLES

| Table          | Purpose        |
| -------------- | -------------- |
| tb_barang      | Auction items  |
| tb_lelang      | Auction events |
| history_lelang | All bids       |
| tb_masyarakat  | Bidders        |
| tb_petugas     | Staff          |
| tb_level       | Staff roles    |

Trigger = updates latest price only.

---

# 5. ANDROID ARCHITECTURE (SIMPLIFIED)

**Activities**

* LoginActivity
* RegisterActivity
* AuctionListActivity
* AuctionDetailActivity
* BidHistoryActivity
* AdminDashboardActivity

**ViewModels**

* AuthVM
* AuctionVM
* BidVM

**Repositories**

* AuthRepo
* AuctionRepo
* BidRepo

---

# 6. API ENDPOINTS (MINIMAL SET)

| Endpoint             | Method | DB                    |
| -------------------- | ------ | --------------------- |
| /register            | POST   | tb_masyarakat         |
| /login               | POST   | tb_masyarakat         |
| /admin/login         | POST   | tb_petugas            |
| /auctions            | GET    | tb_lelang + tb_barang |
| /auction/{id}        | GET    | tb_barang             |
| /bid                 | POST   | history_lelang        |
| /my-bids             | GET    | history_lelang        |
| /admin/create-item   | POST   | tb_barang             |
| /admin/open-auction  | POST   | tb_lelang             |
| /admin/close-auction | POST   | tb_lelang             |

---

# 7. SYSTEM LIMITATIONS (IMPORTANT)

| Issue             | Cause                |
| ----------------- | -------------------- |
| No countdown      | No end_time field    |
| No payment        | No transaction table |
| Winner logic weak | No winner_id         |
| Bids can collide  | No locking           |
| Password insecure | Plain text           |

---

# 8. PERFORMANCE RISK

history_lelang will grow fast.
Need index on:

```sql
CREATE INDEX idx_bid_lelang ON history_lelang(id_lelang);
```

---

# 9. WHAT THIS SYSTEM ACTUALLY IS

This is a **School / Government Auction Demo System**
Admin controlled.
Users only bid.

It is NOT Tokopedia-style marketplace.

---

# 10. BUILD STATUS

| Area                | Ready?           |
| ------------------- | ---------------- |
| Android UI          | ✅                |
| API CRUD            | ✅                |
| Bidding Logic       | ✅                |
| Real-time auction   | ⚠ Manual refresh |
| Production security | ❌                |

---

-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 29 Jan 2026 pada 04.38
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `lelang_digital`
--

DELIMITER $$
--
-- Prosedur
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `cek_tawaran` (IN `p_user` INT)   BEGIN
    SELECT nama_barang, penawaran_harga
    FROM history_lelang
    JOIN tb_barang ON history_lelang.id_barang = tb_barang.id_barang
    WHERE id_user = p_user;
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Struktur dari tabel `history_lelang`
--

CREATE TABLE `history_lelang` (
  `id_history` int(11) NOT NULL,
  `id_lelang` int(11) DEFAULT NULL,
  `id_barang` int(11) DEFAULT NULL,
  `id_user` int(11) DEFAULT NULL,
  `penawaran_harga` int(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Trigger `history_lelang`
--
DELIMITER $$
CREATE TRIGGER `lonceng_tawar` AFTER INSERT ON `history_lelang` FOR EACH ROW BEGIN
    UPDATE tb_lelang
    SET harga_akhir = NEW.penawaran_harga
    WHERE id_lelang = NEW.id_lelang;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Struktur dari tabel `tb_barang`
--

CREATE TABLE `tb_barang` (
  `id_barang` int(11) NOT NULL,
  `nama_barang` varchar(25) DEFAULT NULL,
  `tgl` date DEFAULT NULL,
  `harga_awal` int(20) DEFAULT NULL,
  `deskripsi_barang` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `tb_lelang`
--

CREATE TABLE `tb_lelang` (
  `id_lelang` int(11) NOT NULL,
  `id_barang` int(11) DEFAULT NULL,
  `tgl_lelang` date DEFAULT NULL,
  `harga_akhir` int(20) DEFAULT NULL,
  `id_user` int(11) DEFAULT NULL,
  `id_petugas` int(11) DEFAULT NULL,
  `status` enum('dibuka','ditutup') DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `tb_level`
--

CREATE TABLE `tb_level` (
  `id_level` int(11) NOT NULL,
  `level` enum('administrator','petugas') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `tb_masyarakat`
--

CREATE TABLE `tb_masyarakat` (
  `id_user` int(11) NOT NULL,
  `nama_lengkap` varchar(25) DEFAULT NULL,
  `username` varchar(25) DEFAULT NULL,
  `password` varchar(25) DEFAULT NULL,
  `telp` varchar(25) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `tb_petugas`
--

CREATE TABLE `tb_petugas` (
  `id_petugas` int(11) NOT NULL,
  `nama_petugas` varchar(25) DEFAULT NULL,
  `username` varchar(25) DEFAULT NULL,
  `password` varchar(25) DEFAULT NULL,
  `id_level` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `history_lelang`
--
ALTER TABLE `history_lelang`
  ADD PRIMARY KEY (`id_history`),
  ADD KEY `id_lelang` (`id_lelang`),
  ADD KEY `id_barang` (`id_barang`),
  ADD KEY `id_user` (`id_user`);

--
-- Indeks untuk tabel `tb_barang`
--
ALTER TABLE `tb_barang`
  ADD PRIMARY KEY (`id_barang`);

--
-- Indeks untuk tabel `tb_lelang`
--
ALTER TABLE `tb_lelang`
  ADD PRIMARY KEY (`id_lelang`),
  ADD KEY `id_barang` (`id_barang`),
  ADD KEY `id_user` (`id_user`),
  ADD KEY `id_petugas` (`id_petugas`);

--
-- Indeks untuk tabel `tb_level`
--
ALTER TABLE `tb_level`
  ADD PRIMARY KEY (`id_level`);

--
-- Indeks untuk tabel `tb_masyarakat`
--
ALTER TABLE `tb_masyarakat`
  ADD PRIMARY KEY (`id_user`);

--
-- Indeks untuk tabel `tb_petugas`
--
ALTER TABLE `tb_petugas`
  ADD PRIMARY KEY (`id_petugas`),
  ADD KEY `id_level` (`id_level`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `history_lelang`
--
ALTER TABLE `history_lelang`
  MODIFY `id_history` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `tb_barang`
--
ALTER TABLE `tb_barang`
  MODIFY `id_barang` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `tb_lelang`
--
ALTER TABLE `tb_lelang`
  MODIFY `id_lelang` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `tb_level`
--
ALTER TABLE `tb_level`
  MODIFY `id_level` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `tb_masyarakat`
--
ALTER TABLE `tb_masyarakat`
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `tb_petugas`
--
ALTER TABLE `tb_petugas`
  MODIFY `id_petugas` int(11) NOT NULL AUTO_INCREMENT;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `history_lelang`
--
ALTER TABLE `history_lelang`
  ADD CONSTRAINT `history_lelang_ibfk_1` FOREIGN KEY (`id_lelang`) REFERENCES `tb_lelang` (`id_lelang`),
  ADD CONSTRAINT `history_lelang_ibfk_2` FOREIGN KEY (`id_barang`) REFERENCES `tb_barang` (`id_barang`),
  ADD CONSTRAINT `history_lelang_ibfk_3` FOREIGN KEY (`id_user`) REFERENCES `tb_masyarakat` (`id_user`);

--
-- Ketidakleluasaan untuk tabel `tb_lelang`
--
ALTER TABLE `tb_lelang`
  ADD CONSTRAINT `tb_lelang_ibfk_1` FOREIGN KEY (`id_barang`) REFERENCES `tb_barang` (`id_barang`),
  ADD CONSTRAINT `tb_lelang_ibfk_2` FOREIGN KEY (`id_user`) REFERENCES `tb_masyarakat` (`id_user`),
  ADD CONSTRAINT `tb_lelang_ibfk_3` FOREIGN KEY (`id_petugas`) REFERENCES `tb_petugas` (`id_petugas`);

--
-- Ketidakleluasaan untuk tabel `tb_petugas`
--
ALTER TABLE `tb_petugas`
  ADD CONSTRAINT `tb_petugas_ibfk_1` FOREIGN KEY (`id_level`) REFERENCES `tb_level` (`id_level`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;