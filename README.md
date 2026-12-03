# SI-KOMPENS — Sistem Informasi Manajemen Jam Kompensasi Mahasiswa

**Proyek Mandiri Pemrograman Berorientasi Objek II (PLMKB301 / PLMKK308)**  
**Nama:** Hernawati Indah Pardosi  
**NIM:** 2505181015  
**Program Studi:** D-4 Teknologi Rekayasa Perangkat Lunak — Politeknik Negeri Medan  
**Dosen Pengampu:** Indri Sulistianingsih, S.Kom., M.Cs.

---

## 1. Deskripsi
**SI-KOMPENS** adalah aplikasi desktop berbasis Java 17 (Swing) dan basis data MySQL yang dirancang untuk mengelola pencatatan, perhitungan bobot, serta verifikasi jam kompensasi mahasiswa di lingkungan Politeknik Negeri Medan.

Di kampus vokasi, setiap jam ketidakhadiran tanpa keterangan (alpha) wajib diganti melalui pekerjaan kompensasi. Pencatatan manual rentan menimbulkan selisih rekapitulasi jam, keterlambatan pemantauan tanggungan mahasiswa menjelang ujian akhir, serta ketidaksamaan perhitungan bobot antarjenis tugas. SI-KOMPENS menyelesaikan permasalahan tersebut dengan mengintegrasikan data mahasiswa, dosen penanggung jawab, dan daftar pekerjaan kompensasi ke dalam satu sistem terpusat yang menghitung konversi jam secara polimorfik dan memperbarui sisa tanggungan jam mahasiswa secara otomatis saat pekerjaan diverifikasi.

---

## 2. Fitur
- **Manajemen Data Master (CRUD):** Pengelolaan data mahasiswa beserta beban jam alpha dan data dosen penanggung jawab melalui basis data MySQL (`PreparedStatement`).
- **Pengajuan Pekerjaan Kompensasi Polimorfik:** Mendukung dua kategori pekerjaan dengan perhitungan konversi jam berbeda tanpa rantai `instanceof`:
  - **Kompensasi Akademik (`KompensasiAkademik`):** Bobot konversi **1,5x** dari durasi dasar (dibulatkan ke atas), terhubung dengan mata kuliah dan dosen pengampu.
  - **Kompensasi Fasilitas (`KompensasiFasilitas`):** Bobot konversi **1:1** dari durasi dasar, terhubung dengan lokasi laboratorium/ruangan.
- **Transaksi Verifikasi & Pengurangan Jam Otomatis:** Pengesahan pekerjaan menggunakan kode otorisasi (`DOSEN-POLMED` untuk kategori Akademik dan `LABORAN-POLMED` untuk kategori Fasilitas) yang secara atomik mengubah status pekerjaan menjadi *Selesai* sekaligus mengurangi `sisa_jam_kompensasi` pada tabel `mahasiswa`.
- **Pencarian Real-Time, Filter & Pengurutan:** Penyaringan kata kunci secara langsung (*real-time*), filter kategori pekerjaan, serta pengurutan berdasarkan konversi jam terbesar menggunakan Java Stream Lambda dan `Comparator`.
- **Ekspor Laporan CSV (`SwingWorker`):** Mengekspor rekapitulasi pekerjaan kompensasi ke berkas `.csv` di *thread* latar belakang tanpa membekukan antarmuka GUI.
- **Serialisasi & Pemantau Latar Belakang:** Fitur cadangan (*backup*) dan pemulihan (*restore*) objek `List<PekerjaanKompensasi>` ke berkas biner `.ser`, disertai *background thread* pemantau jumlah tugas yang belum diverifikasi.

---

## 3. Cara Menjalankan

### Prasyarat
- **Java Development Kit (JDK) 17** atau lebih baru.
- **MySQL / MariaDB** (misalnya melalui XAMPP).
- **MySQL Connector/J** (`mysql-connector-j-*.jar`).

### Langkah Instalasi & Eksekusi
1. **Siapkan Basis Data:**
   - Jalankan layanan **Apache** dan **MySQL** pada XAMPP Control Panel.
   - Buka `http://localhost/phpmyadmin`, lalu impor atau jalankan seluruh isi berkas `database_sikompens.sql` untuk membuat basis data `db_sikompens` beserta data contoh.
   - Konfigurasi koneksi default berada di kelas `DatabaseConnection` (`localhost:3306`, database `db_sikompens`, user `root`, password kosong).
2. **Menjalankan dari Berkas Rilis (`.jar`):**
   - Unduh paket rilis (`SI-KOMPENS-v1.0.0.zip`) dari halaman **GitHub Releases** repositori ini dan ekstrak.
   - Pastikan folder `lib/` berada sejajar dengan berkas `SI-KOMPENS.jar`, lalu jalankan perintah berikut melalui terminal/Command Prompt:
     ```bash
     java -jar SI-KOMPENS.jar
     ```
3. **Menjalankan dari Kode Sumber (Apache NetBeans):**
   - Buka proyek `SI-KOMPENS` di Apache NetBeans.
   - Pastikan `mysql-connector-j-*.jar` terpasang pada **Properties > Libraries** dan pustaka **JUnit** terpasang pada **Test Libraries**.
   - Jalankan kelas utama `MainFrame.java` (`Shift + F6`).

---

## 4. Struktur Paket
Aplikasi menerapkan arsitektur **Model–View–Controller (MVC)** dengan pemisahan paket sebagai berikut:

```text
src/
└── sikompens/
    ├── model/          # Entitas domain, interface, abstract class & polimorfisme
    │   ├── Verifiable.java
    │   ├── PekerjaanKompensasi.java
    │   ├── KompensasiAkademik.java
    │   ├── KompensasiFasilitas.java
    │   ├── Mahasiswa.java
    │   └── Dosen.java
    ├── dao/            # Akses basis data MySQL via JDBC PreparedStatement
    │   ├── GenericDAO.java
    │   ├── MahasiswaDAO.java
    │   ├── DosenDAO.java
    │   └── KompensasiDAO.java
    ├── controller/     # Logika bisnis, validasi, koleksi, Lambda & Comparator
    │   └── KompensasiController.java
    ├── view/           # Antarmuka pengguna Java Swing (Event-Driven GUI)
    │   └── MainFrame.java
    ├── util/           # Design Pattern (Factory & Singleton), Serialisasi & Multithreading
    │   ├── DatabaseConnection.java
    │   ├── KompensasiFactory.java
    │   ├── SerialisasiManager.java
    │   ├── ExportCsvWorker.java
    │   ├── PemantauTanggunganWorker.java
    │   └── HasilOperasi.java
    └── exception/      # Hirarki kelas eksepsi khusus aplikasi
        ├── KompensasiException.java
        ├── ValidationException.java
        ├── DatabaseException.java
        ├── InvalidVerificationException.java
        └── SerialisasiException.java

test/
└── sikompens/
    └── test/           # Pengujian unit JUnit (polimorfisme, nilai batas & gagal)
        └── KompensasiTest.java
```

## 5. Class Diagram

![Class Diagram SI-KOMPENS](class-diagram.png)