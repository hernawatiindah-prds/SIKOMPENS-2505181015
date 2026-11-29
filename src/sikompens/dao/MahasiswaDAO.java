/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sikompens.dao;

/**
 *
 * @author HERNAWATI
 */
import sikompens.exception.DatabaseException;
import sikompens.model.Mahasiswa;
import sikompens.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class MahasiswaDAO implements GenericDAO<Mahasiswa, String> {
    @Override
    public void insert(Mahasiswa m) throws DatabaseException {
        String sql = "INSERT INTO mahasiswa (nim, nama, kelas, total_jam_alpha, sisa_jam_kompensasi) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNim());
            ps.setString(2, m.getNama());
            ps.setString(3, m.getKelas());
            ps.setInt(4, m.getTotalJamAlpha());
            ps.setInt(5, m.getSisaJamKompensasi());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambah mahasiswa (pastikan NIM unik): " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Mahasiswa m) throws DatabaseException {
        String sql = "UPDATE mahasiswa SET nama = ?, kelas = ?, total_jam_alpha = ?, sisa_jam_kompensasi = ? WHERE nim = ?";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getKelas());
            ps.setInt(3, m.getTotalJamAlpha());
            ps.setInt(4, m.getSisaJamKompensasi());
            ps.setString(5, m.getNim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui data mahasiswa: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String nim) throws DatabaseException {
        String sql = "DELETE FROM mahasiswa WHERE nim = ?";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus mahasiswa: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Mahasiswa> findAll() throws DatabaseException {
        List<Mahasiswa> list = new ArrayList<>();
        String sql = "SELECT * FROM mahasiswa ORDER BY nim ASC";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Mahasiswa(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("kelas"),
                        rs.getInt("total_jam_alpha"),
                        rs.getInt("sisa_jam_kompensasi")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data mahasiswa: " + e.getMessage(), e);
        }
        return list;
    }
    
}
