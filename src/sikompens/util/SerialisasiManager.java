/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.util;

/**
 * @author HERNAWATI
 * Atribusi AI: Implementasi kelas SerialisasiManager (metode simpanSnapshot dan muatSnapshot)
 * disusun dengan bantuan AI (Google Gemini) untuk menangani serialisasi dan deserialisasi objek
 * daftar pekerjaan kompensasi ke berkas biner (.ser) menggunakan ObjectOutputStream dan ObjectInputStream.
 */
import sikompens.exception.SerialisasiException;
import sikompens.model.PekerjaanKompensasi;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
public class SerialisasiManager {
   public HasilOperasi<File> simpanSnapshot(List<PekerjaanKompensasi> daftar, File fileTujuan) throws SerialisasiException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileTujuan))) {
            oos.writeObject(new ArrayList<>(daftar));
            return new HasilOperasi<>(true, "Snapshot berhasil diserialisasi ke " + fileTujuan.getName(), fileTujuan);
        } catch (IOException e) {
            throw new SerialisasiException("Gagal melakukan serialisasi berkas cadangan: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    public HasilOperasi<List<PekerjaanKompensasi>> muatSnapshot(File fileSumber) throws SerialisasiException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileSumber))) {
            List<PekerjaanKompensasi> hasil = (List<PekerjaanKompensasi>) ois.readObject();
            return new HasilOperasi<>(true, "Berhasil memulihkan " + hasil.size() + " data dari berkas serialisasi.", hasil);
        } catch (IOException | ClassNotFoundException e) {
            throw new SerialisasiException("Gagal membaca berkas serialisasi: " + e.getMessage(), e);
        }
    } 
}
