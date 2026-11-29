/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.model;

/**
 *
 * @author HERNAWATI
 */
public class KompensasiAkademik extends PekerjaanKompensasi {
    private static final long serialVersionUID = 1L;

    private String mataKuliah;
    private Dosen dosenPengampu; // Relasi Agregasi

    public KompensasiAkademik(int idPekerjaan, String nimMahasiswa, String namaPekerjaan,
                              int durasiJam, boolean statusSelesai, String mataKuliah, Dosen dosenPengampu) {
        super(idPekerjaan, nimMahasiswa, namaPekerjaan, durasiJam, statusSelesai);
        this.mataKuliah = mataKuliah;
        this.dosenPengampu = dosenPengampu;
    }

    public String getMataKuliah() { return mataKuliah; }
    public Dosen getDosenPengampu() { return dosenPengampu; }

    @Override
    public String getJenisLabel() {
        return "AKADEMIK";
    }

    @Override
    public String getDeskripsiDetail() {
        String namaDosen = (dosenPengampu != null) ? dosenPengampu.getNamaDosen() : "-";
        return "[AKADEMIK] " + getNamaPekerjaan() + " | MK: " + mataKuliah + " | Dosen: " + namaDosen;
    }

    @Override
    public boolean verifikasiPekerjaan(String kodeOtorisasi) {
        return kodeOtorisasi != null && "DOSEN-POLMED".equalsIgnoreCase(kodeOtorisasi.trim());
    }

    @Override
    public int hitungPenguranganJam() {
        // Bobot kompensasi akademik bernilai 1.5x dari durasi dasar
        return (int) Math.ceil(getDurasiJam() * 1.5);
    }

    @Override
    public String getMataKuliahDb() { return mataKuliah; }

    @Override
    public String getNipDosenDb() { return (dosenPengampu != null) ? dosenPengampu.getNip() : null; }
    
}
