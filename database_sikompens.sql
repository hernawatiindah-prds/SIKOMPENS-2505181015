-- Skrip Basis Data SI-KOMPENS
-- Sistem Informasi Manajemen Jam Kompensasi Mahasiswa (Politeknik Negeri Medan)

CREATE DATABASE IF NOT EXISTS db_sikompens;
USE db_sikompens;

DROP TABLE IF EXISTS pekerjaan_kompensasi;
DROP TABLE IF EXISTS mahasiswa;
DROP TABLE IF EXISTS dosen;

CREATE TABLE mahasiswa (
    nim VARCHAR(15) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    kelas VARCHAR(10) NOT NULL,
    total_jam_alpha INT NOT NULL DEFAULT 0,
    sisa_jam_kompensasi INT NOT NULL DEFAULT 0
);

CREATE TABLE dosen (
    nip VARCHAR(25) PRIMARY KEY,
    nama_dosen VARCHAR(100) NOT NULL,
    bidang_keahlian VARCHAR(100) NOT NULL
);

CREATE TABLE pekerjaan_kompensasi (
    id_pekerjaan INT AUTO_INCREMENT PRIMARY KEY,
    nim_mahasiswa VARCHAR(15) NOT NULL,
    jenis_kompensasi ENUM('AKADEMIK', 'FASILITAS') NOT NULL,
    nama_pekerjaan VARCHAR(150) NOT NULL,
    durasi_jam INT NOT NULL,
    mata_kuliah VARCHAR(100) NULL,
    nip_dosen VARCHAR(25) NULL,
    lokasi_lab VARCHAR(100) NULL,
    status_selesai BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (nim_mahasiswa) REFERENCES mahasiswa(nim) ON DELETE CASCADE,
    FOREIGN KEY (nip_dosen) REFERENCES dosen(nip) ON DELETE SET NULL
);

-- Data Contoh Mahasiswa
INSERT INTO mahasiswa (nim, nama, kelas, total_jam_alpha, sisa_jam_kompensasi) VALUES
('2505181015', 'Hernawati Indah Pardosi', 'TRPL-3B', 12, 12),
('2505181022', 'Elsa Tri Setia Simbolon', 'TRPL-3B', 8, 8),
('2505181030', 'Rahmad Ardiansyah Lubis', 'TRPL-3B', 16, 16);

-- Data Contoh Dosen Penanggung Jawab
INSERT INTO dosen (nip, nama_dosen, bidang_keahlian) VALUES
('198805122015042001', 'Indri Sulistianingsih, S.Kom., M.Kom.', 'Pemrograman Berorientasi Objek'),
('199003152018032002', 'Sharfina Faza, S.Kom., M.Kom.', 'Desain Web & Statistika'),
('198511202014041001', 'Budi Santoso, S.T., M.Kom.', 'Jaringan & Infrastruktur Lab');

-- Data Contoh Pekerjaan Kompensasi
INSERT INTO pekerjaan_kompensasi (nim_mahasiswa, jenis_kompensasi, nama_pekerjaan, durasi_jam, mata_kuliah, nip_dosen, lokasi_lab, status_selesai) VALUES
('2505181015', 'AKADEMIK', 'Rekapitulasi Modul Praktikum Job Sheet 1-13', 4, 'Pemrograman Berorientasi Objek II', '198805122015042001', NULL, FALSE),
('2505181015', 'FASILITAS', 'Pengecekan & Instalasi NetBeans PC Lab', 3, NULL, NULL, 'Lab Komputer Gedung N316', FALSE),
('2505181022', 'FASILITAS', 'Penataan Kabel LAN & Inventaris Switch', 4, NULL, NULL, 'Lab Jaringan Gedung N204', FALSE);