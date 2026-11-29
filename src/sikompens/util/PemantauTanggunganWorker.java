/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.util;

/**
 * @author HERNAWATI
 * Atribusi AI: Struktur kelas PemantauTanggunganWorker (metode run dan hentikan) disusun dengan
 * bantuan AI (Google Gemini) untuk menjalankan pemantauan jumlah tugas belum terverifikasi secara
 * berkala di thread latar belakang dengan mekanisme penghentian aman menggunakan flag volatile.
 */
import sikompens.model.PekerjaanKompensasi;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Supplier;
public class PemantauTanggunganWorker implements Runnable {
    private volatile boolean berjalan = true;
    private final Supplier<List<PekerjaanKompensasi>> penyediaData;
    private final JLabel labelStatus;

    public PemantauTanggunganWorker(Supplier<List<PekerjaanKompensasi>> penyediaData, JLabel labelStatus) {
        this.penyediaData = penyediaData;
        this.labelStatus = labelStatus;
    }

    public void hentikan() {
        berjalan = false;
    }

    @Override
    public void run() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        while (berjalan) {
            try {
                List<PekerjaanKompensasi> daftar = penyediaData.get();
                long belumSelesai = daftar.stream().filter(p -> !p.isStatusSelesai()).count();
                String waktu = LocalTime.now().format(fmt);

                SwingUtilities.invokeLater(() ->
                        labelStatus.setText("Pemantau Aktif [" + waktu + "] — Tugas Belum Diverifikasi: " + belumSelesai)
                );
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
    
}
