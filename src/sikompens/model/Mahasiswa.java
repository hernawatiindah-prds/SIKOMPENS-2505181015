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
public class Mahasiswa implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nim;
    private String nama;
    private String kelas;
    private int totalJamAlpha;
    private int sisaJamKompensasi;

    public Mahasiswa(String nim, String nama, String kelas, int totalJamAlpha, int sisaJamKompensasi) {
        this.nim = nim;
        this.nama = nama;
        this.kelas = kelas;
        this.totalJamAlpha = totalJamAlpha;
        this.sisaJamKompensasi = sisaJamKompensasi;
    }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }
    public int getTotalJamAlpha() { return totalJamAlpha; }
    public void setTotalJamAlpha(int totalJamAlpha) { this.totalJamAlpha = totalJamAlpha; }
    public int getSisaJamKompensasi() { return sisaJamKompensasi; }
    public void setSisaJamKompensasi(int sisaJamKompensasi) { this.sisaJamKompensasi = sisaJamKompensasi; }

    @Override
    public String toString() {
        return nim + " - " + nama + " (" + kelas + ")";
    }
    
}
