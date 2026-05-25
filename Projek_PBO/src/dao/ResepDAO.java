package dao;

import model.Resep;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO - ResepDAO
 * OOP INHERITANCE: implements BaseDAO<Resep>
 */
public class ResepDAO implements BaseDAO<Resep> {

    private static final String BASE_SELECT =
        "SELECT r.id, r.nama_resep, r.porsi, r.id_kategori, " +
        "COALESCE(k.nama_kategori,'-') AS nama_kategori " +
        "FROM resep r LEFT JOIN kategori k ON r.id_kategori = k.id ";

    @Override
    public void insert(Resep r) throws SQLException {
        String sql = "INSERT INTO resep (nama_resep, porsi, id_kategori) VALUES (?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getNamaResep());
            ps.setInt(2, r.getPorsi());
            ps.setInt(3, r.getIdKategori());
            ps.executeUpdate();
            // Ambil id yang baru di-generate
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) r.setId(keys.getInt(1));
        }
    }

    @Override
    public List<Resep> findAll() throws SQLException {
        List<Resep> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(BASE_SELECT + "ORDER BY r.nama_resep")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public Resep findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(BASE_SELECT + "WHERE r.id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    @Override
    public void update(Resep r) throws SQLException {
        String sql = "UPDATE resep SET nama_resep=?, porsi=?, id_kategori=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getNamaResep());
            ps.setInt(2, r.getPorsi());
            ps.setInt(3, r.getIdKategori());
            ps.setInt(4, r.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM resep WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ----- helper -----
    private Resep map(ResultSet rs) throws SQLException {
        return new Resep(
            rs.getInt("id"),
            rs.getString("nama_resep"),
            rs.getInt("porsi"),
            rs.getInt("id_kategori"),
            rs.getString("nama_kategori")
        );
    }
}
