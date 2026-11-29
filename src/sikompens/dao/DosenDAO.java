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
import sikompens.model.Dosen;
import sikompens.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class DosenDAO implements GenericDAO<Dosen, String> {
    @Override
    public void insert(Dosen d) throws DatabaseException {
        String sql = "INSERT INTO dosen (nip, nama_dosen, bidang_keahlian) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getNip());
            ps.setString(2, d.getNamaDosen());
            ps.setString(3, d.getBidangKeahlian());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambah data dosen: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Dosen d) throws DatabaseException {
        String sql = "UPDATE dosen SET nama_dosen = ?, bidang_keahlian = ? WHERE nip = ?";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getNamaDosen());
            ps.setString(2, d.getBidangKeahlian());
            ps.setString(3, d.getNip());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui data dosen: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String nip) throws DatabaseException {
        String sql = "DELETE FROM dosen WHERE nip = ?";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nip);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus data dosen: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Dosen> findAll() throws DatabaseException {
        List<Dosen> list = new ArrayList<>();
        String sql = "SELECT * FROM dosen ORDER BY nama_dosen ASC";
        try (Connection conn = DatabaseConnection.getInstance().createConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Dosen(
                        rs.getString("nip"),
                        rs.getString("nama_dosen"),
                        rs.getString("bidang_keahlian")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data dosen: " + e.getMessage(), e);
        }
        return list;
    }

    public Map<String, Dosen> findAllAsMap() throws DatabaseException {
        Map<String, Dosen> map = new HashMap<>();
        for (Dosen d : findAll()) {
            map.put(d.getNip(), d);
        }
        return map;
    }
    
}
