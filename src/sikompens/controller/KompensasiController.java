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

    /**
     * Menyaring daftar pekerjaan kompensasi berdasarkan kata kunci (NIM atau detail tugas)
     * dan kategori, lalu mengurutkannya berdasarkan potensi pengurangan jam terbesar
     * atau ID pekerjaan terbaru secara menurun.
     *
     * @param sumber           daftar sumber pekerjaan kompensasi dari basis data
     * @param keyword          kata kunci pencarian (diabaikan jika kosong)
     * @param filterJenis      kategori filter ("SEMUA", "AKADEMIK", atau "FASILITAS")
     * @param urutJamTerbanyak true untuk mengurutkan berdasarkan konversi jam terbesar
     * @return daftar pekerjaan kompensasi hasil penyaringan dan pengurutan
     */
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

    /**
     * Menghitung total potensi pengurangan jam kompensasi yang dikelompokkan
     * ke dalam kategori AKADEMIK dan FASILITAS menggunakan perhitungan polimorfik.
     *
     * @param daftar daftar pekerjaan kompensasi yang akan direkapitulasi
     * @return peta (Map) berisi total konversi jam untuk kunci "AKADEMIK" dan "FASILITAS"
     */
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

    /**
     * Memvalidasi masukan pengajuan tugas baru dan menyimpannya ke basis data melalui DAO.
     * Durasi dasar wajib berupa bilangan bulat dalam rentang 1 hingga 40 jam agar tidak
     * melampaui batas maksimal kompensasi dalam satu periode pengajuan.
     *
     * @param jenis         kategori kompensasi ("AKADEMIK" atau "FASILITAS")
     * @param mhs           objek mahasiswa pemilik tanggungan kompensasi
     * @param namaPekerjaan deskripsi singkat pekerjaan kompensasi
     * @param durasiText    teks durasi jam dasar dari form masukan
     * @param matkul        nama mata kuliah (wajib untuk kategori AKADEMIK)
     * @param dosen         dosen pengampu (wajib untuk kategori AKADEMIK)
     * @param lokasiLab     nama laboratorium/ruangan (wajib untuk kategori FASILITAS)
     * @throws ValidationException jika mahasiswa belum dipilih, bidang wajib kosong, atau durasi di luar 1–40 jam
     * @throws DatabaseException   jika terjadi kegagalan penyimpanan ke MySQL
     */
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

    /**
     * Mengesahkan pekerjaan kompensasi menggunakan kode otorisasi kategori terkait
     * ("DOSEN-POLMED" untuk Akademik atau "LABORAN-POLMED" untuk Fasilitas) dan secara
     * atomik mengurangi sisa jam kompensasi mahasiswa di basis data.
     *
     * @param pekerjaan     objek pekerjaan kompensasi yang akan diverifikasi
     * @param kodeOtorisasi kode otorisasi dari dosen pengampu atau laboran
     * @throws InvalidVerificationException jika kode otorisasi salah atau pekerjaan sudah berstatus selesai
     * @throws DatabaseException            jika pembaruan transaksi di MySQL gagal
     */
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
