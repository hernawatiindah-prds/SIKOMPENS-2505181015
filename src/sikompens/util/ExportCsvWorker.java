/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.util;

/**
 * @author HERNAWATI
 * Atribusi AI: Implementasi kelas ExportCsvWorker (turunan SwingWorker) dan metode doInBackground
 * disusun dengan bantuan AI (Google Gemini) untuk mengekspor laporan data kompensasi ke format CSV
 * di thread latar belakang tanpa membekukan antarmuka pengguna (GUI).
 */
import sikompens.model.PekerjaanKompensasi;
import javax.swing.SwingWorker;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
public class ExportCsvWorker extends SwingWorker<File, Void> {
    private final List<PekerjaanKompensasi> daftarTugas;
    private final File targetFile;

    public ExportCsvWorker(List<PekerjaanKompensasi> daftarTugas, File targetFile) {
        this.daftarTugas = daftarTugas;
        this.targetFile = targetFile;
    }

    @Override
    protected File doInBackground() throws Exception {
        try (PrintWriter writer = new PrintWriter(new FileWriter(targetFile))) {
            writer.println("ID,NIM Mahasiswa,Jenis,Deskripsi Detail,Durasi Dasar (Jam),Konversi Pengurangan (Jam),Status");
            for (PekerjaanKompensasi p : daftarTugas) {
                if (isCancelled()) {
                    break;
                }
                String status = p.isStatusSelesai() ? "Selesai" : "Belum Selesai";
                String detailAman = p.getDeskripsiDetail().replace(",", ";");
                writer.printf("%d,%s,%s,%s,%d,%d,%s%n",
                        p.getIdPekerjaan(),
                        p.getNimMahasiswa(),
                        p.getJenisLabel(),
                        detailAman,
                        p.getDurasiJam(),
                        p.hitungPenguranganJam(),
                        status);
            }
        }
        return targetFile;
    }
    
}
