package dao;

import model.DetailResep;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO - DetailResepDAO
 * OOP INHERITANCE: implements BaseDAO<DetailResep>
 * Tambahan method khusus: findByResepId, deleteByResepId
 */
public class DetailResepDAO implements BaseDAO<DetailResep> {

    @Override
    public void insert(DetailResep d) throws SQLException {
        String sql = "INSERT INTO detail_resep (id_resep, nama_bahan, jumlah, satuan) VALUES (?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getIdResep());
            ps.setString(2, d.getNamaBahan());
            ps.setDouble(3, d.getJumlah());
            ps.setString(4, d.getSatuan());
            ps.executeUpdate();
        }
    }

    /**
     * Mengambil semua bahan milik satu resep berdasarkan id_resep.
     */
    public List<DetailResep> findByResepId(int idResep) throws SQLException {
        List<DetailResep> list = new ArrayList<>();
        String sql = "SELECT id, id_resep, nama_bahan, jumlah, satuan " +
                     "FROM detail_resep WHERE id_resep=? ORDER BY id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idResep);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new DetailResep(
                    rs.getInt("id"),
                    rs.getInt("id_resep"),
                    rs.getString("nama_bahan"),
                    rs.getDouble("jumlah"),
                    rs.getString("satuan")
                ));
            }
        }
        return list;
    }

    /**
     * Menghapus SEMUA bahan milik satu resep (dipakai saat update resep).
     */
    public void deleteByResepId(int idResep) throws SQLException {
        String sql = "DELETE FROM detail_resep WHERE id_resep=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idResep);
            ps.executeUpdate();
        }
    }

    // ---- metode BaseDAO yang jarang dipakai tapi wajib diimplementasi ----

    @Override
    public List<DetailResep> findAll() throws SQLException {
        List<DetailResep> list = new ArrayList<>();
        String sql = "SELECT id, id_resep, nama_bahan, jumlah, satuan FROM detail_resep";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new DetailResep(rs.getInt("id"), rs.getInt("id_resep"),
                    rs.getString("nama_bahan"), rs.getDouble("jumlah"), rs.getString("satuan")));
        }
        return list;
    }

    @Override
    public DetailResep findById(int id) throws SQLException {
        String sql = "SELECT id, id_resep, nama_bahan, jumlah, satuan FROM detail_resep WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return new DetailResep(rs.getInt("id"), rs.getInt("id_resep"),
                    rs.getString("nama_bahan"), rs.getDouble("jumlah"), rs.getString("satuan"));
        }
        return null;
    }

    @Override
    public void update(DetailResep d) throws SQLException {
        String sql = "UPDATE detail_resep SET nama_bahan=?, jumlah=?, satuan=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getNamaBahan());
            ps.setDouble(2, d.getJumlah());
            ps.setString(3, d.getSatuan());
            ps.setInt(4, d.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM detail_resep WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
