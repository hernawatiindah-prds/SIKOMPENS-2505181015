/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.model;

/**
 *
 * @author HERNAWATI
 */
public class KompensasiFasilitas extends PekerjaanKompensasi {
    private static final long serialVersionUID = 1L;

    private String lokasiLab;

    public KompensasiFasilitas(int idPekerjaan, String nimMahasiswa, String namaPekerjaan,
                               int durasiJam, boolean statusSelesai, String lokasiLab) {
        super(idPekerjaan, nimMahasiswa, namaPekerjaan, durasiJam, statusSelesai);
        this.lokasiLab = lokasiLab;
    }

    public String getLokasiLab() { return lokasiLab; }

    @Override
    public String getJenisLabel() {
        return "FASILITAS";
    }

    @Override
    public String getDeskripsiDetail() {
        return "[FASILITAS] " + getNamaPekerjaan() + " | Lokasi: " + lokasiLab;
    }

    @Override
    public boolean verifikasiPekerjaan(String kodeOtorisasi) {
        return kodeOtorisasi != null && "LABORAN-POLMED".equalsIgnoreCase(kodeOtorisasi.trim());
    }

    @Override
    public int hitungPenguranganJam() {
        // Bobot kompensasi fasilitas bernilai rasio 1:1
        return getDurasiJam();
    }

    @Override
    public String getLokasiLabDb() { return lokasiLab; }
    
}
