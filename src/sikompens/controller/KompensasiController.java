/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.controller;

/**
 *
 * @author HERNAWATI
 */
import sikompens.dao.DosenDAO;
import sikompens.dao.KompensasiDAO;
import sikompens.dao.MahasiswaDAO;
import sikompens.exception.DatabaseException;
import sikompens.exception.InvalidVerificationException;
import sikompens.exception.SerialisasiException;
import sikompens.exception.ValidationException;
import sikompens.model.Dosen;
import sikompens.model.Mahasiswa;
import sikompens.model.PekerjaanKompensasi;
import sikompens.util.HasilOperasi;
import sikompens.util.KompensasiFactory;
import sikompens.util.SerialisasiManager;
import java.io.File;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
public class KompensasiController {
    private final KompensasiDAO kompensasiDAO = new KompensasiDAO();
    private final MahasiswaDAO mahasiswaDAO = new MahasiswaDAO();
    private final DosenDAO dosenDAO = new DosenDAO();
    private final SerialisasiManager serialisasiManager = new SerialisasiManager();

    public List<PekerjaanKompensasi> getSemuaKompensasi() throws DatabaseException {
        return kompensasiDAO.findAll();
    }

    public List<PekerjaanKompensasi> filterDanUrutkan(List<PekerjaanKompensasi> sumber, String keyword, String filterJenis, boolean urutJamTerbanyak) {
        return sumber.stream()
                .filter(p -> keyword == null || keyword.trim().isEmpty()
                        || p.getDeskripsiDetail().toLowerCase().contains(keyword.toLowerCase())
                        || p.getNimMahasiswa().contains(keyword.trim()))
                .filter(p -> "SEMUA".equalsIgnoreCase(filterJenis)
                        || p.getJenisLabel().equalsIgnoreCase(filterJenis))
                .sorted(urutJamTerbanyak
                        ? Comparator.comparingInt(PekerjaanKompensasi::hitungPenguranganJam).reversed()
                        : Comparator.comparingInt(PekerjaanKompensasi::getIdPekerjaan).reversed())
                .collect(Collectors.toList());
    }

    public Map<String, Integer> hitungRekapJamPerKategori(List<PekerjaanKompensasi> daftar) {
        Map<String, Integer> rekap = new HashMap<>();
        rekap.put("AKADEMIK", 0);
        rekap.put("FASILITAS", 0);
        for (PekerjaanKompensasi p : daftar) {
            String jenis = p.getJenisLabel();
            rekap.put(jenis, rekap.getOrDefault(jenis, 0) + p.hitungPenguranganJam());
        }
        return rekap;
    }

    public void tambahKompensasi(String jenis, Mahasiswa mhs, String namaPekerjaan, String durasiText,
                                 String matkul, Dosen dosen, String lokasiLab)
            throws ValidationException, DatabaseException {

        if (mhs == null) {
            throw new ValidationException("Pilih mahasiswa terlebih dahulu.");
        }
        if (namaPekerjaan == null || namaPekerjaan.trim().isEmpty()) {
            throw new ValidationException("Nama pekerjaan kompensasi wajib diisi.");
        }
        int durasi;
        try {
            durasi = Integer.parseInt(durasiText.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Durasi jam harus berupa angka bulat yang valid.");
        }
        if (durasi <= 0 || durasi > 40) {
            throw new ValidationException("Durasi jam harus berada di antara 1 sampai 40 jam.");
        }

        PekerjaanKompensasi baru = KompensasiFactory.createPekerjaan(
                jenis, 0, mhs.getNim(), namaPekerjaan, durasi, false, matkul, dosen, lokasiLab
        );
        kompensasiDAO.insert(baru);
    }

    public void ubahKompensasi(PekerjaanKompensasi target, String namaPekerjaan, String durasiText)
            throws ValidationException, DatabaseException {
        if (namaPekerjaan == null || namaPekerjaan.trim().isEmpty()) {
            throw new ValidationException("Nama pekerjaan kompensasi tidak boleh kosong.");
        }
        int durasi;
        try {
            durasi = Integer.parseInt(durasiText.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Durasi jam harus berupa angka bulat.");
        }
        if (durasi <= 0 || durasi > 40) {
            throw new ValidationException("Durasi jam harus antara 1 sampai 40 jam.");
        }
        target.setNamaPekerjaan(namaPekerjaan.trim());
        target.setDurasiJam(durasi);
        kompensasiDAO.update(target);
    }

    public void hapusKompensasi(int idPekerjaan) throws DatabaseException {
        kompensasiDAO.delete(idPekerjaan);
    }

    public void verifikasiKompensasi(PekerjaanKompensasi pekerjaan, String kodeOtorisasi)
            throws InvalidVerificationException, DatabaseException {
        kompensasiDAO.verifikasiDanKurangiJam(pekerjaan, kodeOtorisasi);
    }

    public HasilOperasi<File> backupSerialisasi(List<PekerjaanKompensasi> daftar, File file) throws SerialisasiException {
        return serialisasiManager.simpanSnapshot(daftar, file);
    }

    public HasilOperasi<List<PekerjaanKompensasi>> restoreSerialisasi(File file) throws SerialisasiException {
        return serialisasiManager.muatSnapshot(file);
    }

    public List<Mahasiswa> getSemuaMahasiswa() throws DatabaseException { return mahasiswaDAO.findAll(); }

    public void tambahMahasiswa(String nim, String nama, String kelas, int jamAlpha) throws ValidationException, DatabaseException {
        if (nim.trim().isEmpty() || nama.trim().isEmpty() || kelas.trim().isEmpty()) {
            throw new ValidationException("NIM, Nama, dan Kelas mahasiswa wajib diisi.");
        }
        if (jamAlpha < 0) {
            throw new ValidationException("Jam alpha tidak boleh negatif.");
        }
        mahasiswaDAO.insert(new Mahasiswa(nim.trim(), nama.trim(), kelas.trim(), jamAlpha, jamAlpha));
    }

    public void hapusMahasiswa(String nim) throws DatabaseException { mahasiswaDAO.delete(nim); }

    public List<Dosen> getSemuaDosen() throws DatabaseException { return dosenDAO.findAll(); }

    public void tambahDosen(String nip, String nama, String bidang) throws ValidationException, DatabaseException {
        if (nip.trim().isEmpty() || nama.trim().isEmpty() || bidang.trim().isEmpty()) {
            throw new ValidationException("NIP, Nama Dosen, dan Bidang Keahlian wajib diisi.");
        }
        dosenDAO.insert(new Dosen(nip.trim(), nama.trim(), bidang.trim()));
    }

    public void hapusDosen(String nip) throws DatabaseException { dosenDAO.delete(nip); }
}
