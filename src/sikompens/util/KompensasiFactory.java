/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.util;

/**
 * Factory Pattern dipilih pada kelas KompensasiFactory untuk memusatkan proses
 * validasi dan instansiasi objek turunan PekerjaanKompensasi agar lapisan
 * KompensasiController maupun MainFrame tidak bergantung langsung pada konstruktor
 * kelas konkret. Pemisahan ini menjaga kode pemanggil tetap sederhana dan menghindari
 * duplikasi logika pembuatan objek di banyak tempat. Terdapat dua kemungkinan nyata
 * di lingkungan Politeknik Negeri Medan yang membuat pattern ini dibutuhkan: pertama,
 * penambahan kategori kompensasi baru di masa depan seperti Kompensasi Administrasi
 * Jurusan atau Kompensasi Kegiatan Kemahasiswaan tanpa mengubah kode antarmuka pengguna;
 * kedua, penambahan fitur impor data tugas kompensasi secara massal dari berkas CSV
 * atau sistem akademik yang tetap dapat memakai satu pintu instansiasi yang sama.
 * 
 * @author HERNAWATI
 * Atribusi AI: Seluruh struktur kelas KompensasiFactory (Factory Pattern) dan metode
 * createPekerjaan disusun dengan bantuan AI (Google Gemini) untuk memusatkan logika
 * instansiasi objek KompensasiAkademik dan KompensasiFasilitas agar terpisah dari lapisan GUI dan DAO.
 */
import sikompens.exception.ValidationException;
import sikompens.model.*;
public class KompensasiFactory {
    public static PekerjaanKompensasi createPekerjaan(
            String jenis, int id, String nimMahasiswa, String namaPekerjaan,
            int durasiJam, boolean statusSelesai, String mataKuliah, Dosen dosen, String lokasiLab)
            throws ValidationException {

        if ("AKADEMIK".equalsIgnoreCase(jenis)) {
            if (mataKuliah == null || mataKuliah.trim().isEmpty()) {
                throw new ValidationException("Mata kuliah wajib diisi untuk Kompensasi Akademik.");
            }
            if (dosen == null) {
                throw new ValidationException("Dosen penanggung jawab wajib dipilih untuk Kompensasi Akademik.");
            }
            return new KompensasiAkademik(id, nimMahasiswa, namaPekerjaan.trim(), durasiJam, statusSelesai, mataKuliah.trim(), dosen);
        } else if ("FASILITAS".equalsIgnoreCase(jenis)) {
            if (lokasiLab == null || lokasiLab.trim().isEmpty()) {
                throw new ValidationException("Lokasi laboratorium/ruangan wajib diisi untuk Kompensasi Fasilitas.");
            }
            return new KompensasiFasilitas(id, nimMahasiswa, namaPekerjaan.trim(), durasiJam, statusSelesai, lokasiLab.trim());
        }
        throw new ValidationException("Jenis kompensasi tidak dikenali: " + jenis);
    }
}
