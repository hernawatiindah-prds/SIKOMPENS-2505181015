/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.model;

/**
 *
 * @author HERNAWATI
 */
import java.io.Serializable;
public abstract class PekerjaanKompensasi implements Verifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private int idPekerjaan;
    private String nimMahasiswa;
    private String namaPekerjaan;
    private int durasiJam;
    private boolean statusSelesai;

    public PekerjaanKompensasi(int idPekerjaan, String nimMahasiswa, String namaPekerjaan, int durasiJam, boolean statusSelesai) {
        this.idPekerjaan = idPekerjaan;
        this.nimMahasiswa = nimMahasiswa;
        this.namaPekerjaan = namaPekerjaan;
        this.durasiJam = durasiJam;
        this.statusSelesai = statusSelesai;
    }

    public int getIdPekerjaan() { return idPekerjaan; }
    public void setIdPekerjaan(int idPekerjaan) { this.idPekerjaan = idPekerjaan; }
    public String getNimMahasiswa() { return nimMahasiswa; }
    public String getNamaPekerjaan() { return namaPekerjaan; }
    public void setNamaPekerjaan(String namaPekerjaan) { this.namaPekerjaan = namaPekerjaan; }
    public int getDurasiJam() { return durasiJam; }
    public void setDurasiJam(int durasiJam) { this.durasiJam = durasiJam; }
    public boolean isStatusSelesai() { return statusSelesai; }
    public void setStatusSelesai(boolean statusSelesai) { this.statusSelesai = statusSelesai; }
    
    /**
     * Menghasilkan label kategori pekerjaan ("AKADEMIK" atau "FASILITAS") secara polimorfik
     * tanpa memerlukan pengecekan tipe objek menggunakan operator instanceof.
     *
     * @return teks label kategori pekerjaan kompensasi
     */

    public abstract String getJenisLabel();
    public abstract String getDeskripsiDetail();

    // Hook polimorfik untuk persistensi kolom spesifik tanpa instanceof
    public String getMataKuliahDb() { return null; }
    public String getNipDosenDb() { return null; }
    public String getLokasiLabDb() { return null; }
}

