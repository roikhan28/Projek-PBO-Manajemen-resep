package dao;

import model.Kategori;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO - KategoriDAO
 * OOP INHERITANCE: implements BaseDAO<Kategori>
 */
public class KategoriDAO implements BaseDAO<Kategori> {

    @Override
    public void insert(Kategori k) throws SQLException {
        String sql = "INSERT INTO kategori (nama_kategori) VALUES (?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKategori());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Kategori> findAll() throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id, nama_kategori FROM kategori ORDER BY nama_kategori";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new Kategori(rs.getInt("id"), rs.getString("nama_kategori")));
        }
        return list;
    }

    @Override
    public Kategori findById(int id) throws SQLException {
        String sql = "SELECT id, nama_kategori FROM kategori WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return new Kategori(rs.getInt("id"), rs.getString("nama_kategori"));
        }
        return null;
    }

    @Override
    public void update(Kategori k) throws SQLException {
        String sql = "UPDATE kategori SET nama_kategori=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKategori());
            ps.setInt(2, k.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
