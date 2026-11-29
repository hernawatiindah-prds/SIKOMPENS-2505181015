/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.dao;

/**
 * @author HERNAWATI
 * Atribusi AI: Logika transaksi JDBC (setAutoCommit, commit, dan rollback) pada metode
 * verifikasiDanKurangiJam disusun dengan bantuan AI (Google Gemini) untuk memastikan pembaruan
 * status pekerjaan kompensasi dan pengurangan sisa jam mahasiswa berjalan secara atomik.
 */
import sikompens.exception.DatabaseException;
import sikompens.exception.InvalidVerificationException;
import sikompens.exception.ValidationException;
import sikompens.model.Dosen;
import sikompens.model.PekerjaanKompensasi;
import sikompens.util.DatabaseConnection;
import sikompens.util.KompensasiFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class KompensasiDAO implements GenericDAO<PekerjaanKompensasi, Integer> {
    private final DosenDAO dosenDAO = new DosenDAO();

    @Override
    public void insert(PekerjaanKompensasi p) throws DatabaseException {
        String sql = "INSERT INTO pekerjaan_kompensasi (nim_mahasiswa, jenis_kompensasi, nama_pekerjaan, durasi_jam, mata_kuliah, nip_dosen, lokasi_lab, status_selesai) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNimMahasiswa());
            ps.setString(2, p.getJenisLabel());
            ps.setString(3, p.getNamaPekerjaan());
            ps.setInt(4, p.getDurasiJam());
            ps.setString(5, p.getMataKuliahDb());
            ps.setString(6, p.getNipDosenDb());
            ps.setString(7, p.getLokasiLabDb());
            ps.setBoolean(8, p.isStatusSelesai());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan pekerjaan kompensasi: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(PekerjaanKompensasi p) throws DatabaseException {
        String sql = "UPDATE pekerjaan_kompensasi SET nama_pekerjaan = ?, durasi_jam = ? WHERE id_pekerjaan = ?";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPekerjaan());
            ps.setInt(2, p.getDurasiJam());
            ps.setInt(3, p.getIdPekerjaan());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui pekerjaan kompensasi: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer idPekerjaan) throws DatabaseException {
        String sql = "DELETE FROM pekerjaan_kompensasi WHERE id_pekerjaan = ?";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPekerjaan);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus pekerjaan kompensasi: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PekerjaanKompensasi> findAll() throws DatabaseException {
        List<PekerjaanKompensasi> list = new ArrayList<>();
        Map<String, Dosen> mapDosen = dosenDAO.findAllAsMap();
        String sql = "SELECT * FROM pekerjaan_kompensasi ORDER BY id_pekerjaan DESC";

        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_pekerjaan");
                String nim = rs.getString("nim_mahasiswa");
                String jenis = rs.getString("jenis_kompensasi");
                String nama = rs.getString("nama_pekerjaan");
                int durasi = rs.getInt("durasi_jam");
                boolean selesai = rs.getBoolean("status_selesai");
                String matkul = rs.getString("mata_kuliah");
                String nipDosen = rs.getString("nip_dosen");
                String lokasi = rs.getString("lokasi_lab");

                Dosen dosen = (nipDosen != null) ? mapDosen.get(nipDosen) : null;
                PekerjaanKompensasi item = KompensasiFactory.createPekerjaan(
                        jenis, id, nim, nama, durasi, selesai, matkul, dosen, lokasi
                );
                list.add(item);
            }
        } catch (SQLException | ValidationException e) {
            throw new DatabaseException("Gagal memuat daftar pekerjaan kompensasi: " + e.getMessage(), e);
        }
        return list;
    }

    public void verifikasiDanKurangiJam(PekerjaanKompensasi pekerjaan, String kodeOtorisasi)
            throws InvalidVerificationException, DatabaseException {

        if (pekerjaan.isStatusSelesai()) {
            throw new InvalidVerificationException("Pekerjaan kompensasi ini sudah berstatus Selesai.");
        }
        if (!pekerjaan.verifikasiPekerjaan(kodeOtorisasi)) {
            throw new InvalidVerificationException(
                    "Kode otorisasi salah! Gunakan 'DOSEN-POLMED' untuk Akademik atau 'LABORAN-POLMED' untuk Fasilitas."
            );
        }

        String sqlUpdateTugas = "UPDATE pekerjaan_kompensasi SET status_selesai = TRUE WHERE id_pekerjaan = ?";
        String sqlUpdateMhs = "UPDATE mahasiswa SET sisa_jam_kompensasi = GREATEST(0, sisa_jam_kompensasi - ?) WHERE nim = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().createConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psTugas = conn.prepareStatement(sqlUpdateTugas)) {
                psTugas.setInt(1, pekerjaan.getIdPekerjaan());
                psTugas.executeUpdate();
            }

            try (PreparedStatement psMhs = conn.prepareStatement(sqlUpdateMhs)) {
                psMhs.setInt(1, pekerjaan.hitungPenguranganJam());
                psMhs.setString(2, pekerjaan.getNimMahasiswa());
                psMhs.executeUpdate();
            }

            conn.commit();
            pekerjaan.setStatusSelesai(true);
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new DatabaseException("Gagal melakukan rollback transaksi: " + ex.getMessage(), ex);
                }
            }
            throw new DatabaseException("Gagal memproses transaksi verifikasi kompensasi: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    throw new DatabaseException("Gagal menutup koneksi database: " + e.getMessage(), e);
                }
            }
        }
    }
    
}
