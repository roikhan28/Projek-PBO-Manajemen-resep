package controller;

import dao.DetailResepDAO;
import dao.KategoriDAO;
import dao.ResepDAO;
import model.DetailResep;
import model.Kategori;
import model.Resep;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLLER - ResepController
 * Penghubung antara View dan DAO.
 * Berisi validasi input dan logika bisnis.
 *
 * MVC: View → Controller → DAO → Database
 */
public class ResepController {

    private final ResepDAO       resepDAO       = new ResepDAO();
    private final DetailResepDAO detailDAO      = new DetailResepDAO();
    private final KategoriDAO    kategoriDAO    = new KategoriDAO();

    // =====================================================================
    //  RESEP - CRUD
    // =====================================================================

    /**
     * Menyimpan resep baru beserta daftar bahannya (transaksi).
     * @return pesan hasil
     */
    public String tambahResep(String namaResep, String porsiStr,
                               int idKategori, List<DetailResep> listBahan) {
        try {
            // Validasi
            if (namaResep.trim().isEmpty())
                return "❌ Nama resep tidak boleh kosong!";

            int porsi;
            try { porsi = Integer.parseInt(porsiStr.trim()); }
            catch (NumberFormatException e) { return "❌ Porsi harus berupa angka!"; }
            if (porsi <= 0) return "❌ Porsi harus lebih dari 0!";

            if (listBahan == null || listBahan.isEmpty())
                return "❌ Minimal tambahkan 1 bahan!";

            // Simpan resep, id akan di-set otomatis oleh DAO
            Resep resep = new Resep(namaResep.trim(), porsi, idKategori);
            resepDAO.insert(resep);

            // Simpan semua bahan dengan id_resep yang baru
            for (DetailResep d : listBahan) {
                d.setIdResep(resep.getId());
                detailDAO.insert(d);
            }

            return "✅ Resep '" + namaResep + "' berhasil ditambahkan!";
        } catch (SQLException e) {
            return "❌ Gagal menyimpan: " + e.getMessage();
        }
    }

    /**
     * Mengupdate resep dan mengganti seluruh bahan-bahannya.
     */
    public String updateResep(int id, String namaResep, String porsiStr,
                               int idKategori, List<DetailResep> listBahan) {
        try {
            if (namaResep.trim().isEmpty())
                return "❌ Nama resep tidak boleh kosong!";

            int porsi;
            try { porsi = Integer.parseInt(porsiStr.trim()); }
            catch (NumberFormatException e) { return "❌ Porsi harus berupa angka!"; }
            if (porsi <= 0) return "❌ Porsi harus lebih dari 0!";

            if (listBahan == null || listBahan.isEmpty())
                return "❌ Minimal tambahkan 1 bahan!";

            Resep resep = new Resep(namaResep.trim(), porsi, idKategori);
            resep.setId(id);
            resepDAO.update(resep);

            // Hapus semua bahan lama, ganti dengan bahan baru
            detailDAO.deleteByResepId(id);
            for (DetailResep d : listBahan) {
                d.setIdResep(id);
                detailDAO.insert(d);
            }

            return "✅ Resep '" + namaResep + "' berhasil diupdate!";
        } catch (SQLException e) {
            return "❌ Gagal update: " + e.getMessage();
        }
    }

    /**
     * Menghapus resep (bahan terhapus otomatis karena ON DELETE CASCADE).
     */
    public String hapusResep(int id, String namaResep) {
        try {
            resepDAO.delete(id);
            return "✅ Resep '" + namaResep + "' berhasil dihapus!";
        } catch (SQLException e) {
            return "❌ Gagal menghapus: " + e.getMessage();
        }
    }

    public List<Resep> getAllResep() throws SQLException {
        return resepDAO.findAll();
    }

    public Resep getResepById(int id) throws SQLException {
        return resepDAO.findById(id);
    }

    // =====================================================================
    //  DETAIL / BAHAN
    // =====================================================================

    public List<DetailResep> getBahanByResepId(int idResep) throws SQLException {
        return detailDAO.findByResepId(idResep);
    }

    // =====================================================================
    //  HITUNG RESEP  ← Fitur utama
    // =====================================================================

    /**
     * Menghitung ulang jumlah semua bahan untuk porsi baru.
     *
     * Rumus: jumlah_baru = jumlah_dasar × (porsi_baru / porsi_dasar)
     *
     * @param idResep   ID resep yang dipilih
     * @param porsiStr  Porsi baru yang diinput user (String dari JTextField)
     * @return  List DetailResep dengan jumlah yang sudah dihitung ulang,
     *          atau list kosong + pesan error jika gagal.
     */
    public HasilHitung hitungDetailResep(int idResep, String porsiStr) {
        try {
            // Validasi input porsi
            double porsiBaru;
            try {
                porsiBaru = Double.parseDouble(porsiStr.trim());
            } catch (NumberFormatException e) {
                return new HasilHitung("❌ Porsi baru harus berupa angka!", null, 0);
            }
            if (porsiBaru <= 0)
                return new HasilHitung("❌ Porsi baru harus lebih dari 0!", null, 0);

            // Ambil data resep (untuk porsi dasar)
            Resep resep = resepDAO.findById(idResep);
            if (resep == null)
                return new HasilHitung("❌ Resep tidak ditemukan!", null, 0);

            double porsiDasar = resep.getPorsi();

            // Ambil semua bahan resep
            List<DetailResep> listBahan = detailDAO.findByResepId(idResep);
            if (listBahan.isEmpty())
                return new HasilHitung("❌ Resep ini belum memiliki bahan!", null, 0);

            // Hitung ulang setiap bahan
            List<DetailResep> hasilList = new ArrayList<>();
            for (DetailResep d : listBahan) {
                double jumlahBaru = d.getJumlah() * (porsiBaru / porsiDasar);
                // Buat objek baru agar data asli tidak berubah
                DetailResep hasil = new DetailResep(d.getNamaBahan(), jumlahBaru, d.getSatuan());
                hasilList.add(hasil);
            }

            return new HasilHitung(null, hasilList, porsiBaru);

        } catch (SQLException e) {
            return new HasilHitung("❌ Error database: " + e.getMessage(), null, 0);
        }
    }

    /**
     * Inner class untuk membungkus hasil hitungDetailResep.
     * Bisa berisi data ATAU pesan error.
     */
    public static class HasilHitung {
        private final String           pesanError;
        private final List<DetailResep> listBahan;
        private final double            porsiBaru;

        public HasilHitung(String pesanError, List<DetailResep> listBahan, double porsiBaru) {
            this.pesanError = pesanError;
            this.listBahan  = listBahan;
            this.porsiBaru  = porsiBaru;
        }

        public boolean isError()              { return pesanError != null; }
        public String  getPesanError()        { return pesanError; }
        public List<DetailResep> getListBahan() { return listBahan; }
        public double  getPorsiBaru()         { return porsiBaru; }
    }

    // =====================================================================
    //  KATEGORI
    // =====================================================================

    public List<Kategori> getAllKategori() throws SQLException {
        return kategoriDAO.findAll();
    }
}
