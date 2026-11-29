/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.test;

/**
 * @author HERNAWATI
 * Atribusi AI: Rancangan kasus uji JUnit 5 (pengujian polimorfisme konversi jam, nilai batas durasi,
 * dan keadaan gagal verifikasi) pada kelas KompensasiTest disusun dengan bantuan AI (Google Gemini)
 * untuk memvalidasi logika bisnis sebelum rilis aplikasi.
 */
import sikompens.controller.KompensasiController;
import sikompens.exception.ValidationException;
import sikompens.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class KompensasiTest {
    // 1. Uji Polimorfisme perhitungan konversi jam Akademik (1.5x)
    @Test
    public void testHitungPenguranganJamAkademik() {
        Dosen dosen = new Dosen("19880512", "Indri Sulistianingsih", "PBO");
        PekerjaanKompensasi p = new KompensasiAkademik(1, "2505181015", "Rekap Modul", 4, false, "PBO II", dosen);
        assertEquals(6, p.hitungPenguranganJam());
    }

    // 2. Uji Polimorfisme perhitungan konversi jam Fasilitas (1:1)
    @Test
    public void testHitungPenguranganJamFasilitas() {
        PekerjaanKompensasi p = new KompensasiFasilitas(2, "2505181015", "Maintenance Lab", 5, false, "Lab N316");
        assertEquals(5, p.hitungPenguranganJam());
    }

    // 3. Uji Nilai Batas Bawah (Boundary Value: durasi = 0 harus ditolak)
    @Test
    public void testBoundaryDurasiNolDitolak() {
        KompensasiController controller = new KompensasiController();
        Mahasiswa mhs = new Mahasiswa("2505181015", "Hernawati", "TRPL-3B", 10, 10);
        assertThrows(ValidationException.class, () -> {
            controller.tambahKompensasi("FASILITAS", mhs, "Cek Jaringan", "0", null, null, "Lab N204");
        });
    }

    // 4. Uji Nilai Batas Atas (Boundary Value: durasi = 41 jam melebihi batas maksimal 40 jam)
    @Test
    public void testBoundaryDurasiMelebihiBatasMaksimal() {
        KompensasiController controller = new KompensasiController();
        Mahasiswa mhs = new Mahasiswa("2505181015", "Hernawati", "TRPL-3B", 10, 10);
        assertThrows(ValidationException.class, () -> {
            controller.tambahKompensasi("FASILITAS", mhs, "Cek Jaringan", "41", null, null, "Lab N204");
        });
    }

    // 5. Uji Keadaan Gagal (Failure State: Kode otorisasi salah)
    @Test
    public void testVerifikasiKodeOtorisasiSalah() {
        PekerjaanKompensasi p = new KompensasiFasilitas(2, "2505181015", "Maintenance Lab", 3, false, "Lab N316");
        assertFalse(p.verifikasiPekerjaan("KODE-PALSU"));
    }
}
