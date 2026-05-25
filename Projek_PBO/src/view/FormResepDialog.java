package view;

import controller.ResepController;
import model.DetailResep;
import model.Kategori;
import model.Resep;
import util.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * VIEW - FormResepDialog
 * Form tambah / edit resep.
 *
 * FITUR UTAMA:
 *  - Input data resep (nama, porsi, kategori)
 *  - JTable EDITABLE untuk input bahan (Nama Bahan, Jumlah, Satuan)
 *  - Tombol "Tambah Baris" dan "Hapus Baris" pada tabel bahan
 */
public class FormResepDialog extends JDialog {

    // ---- Field resep ----
    private JTextField    txtNama, txtPorsi;
    private JComboBox<Kategori> cmbKategori;

    // ---- Tabel bahan ----
    private JTable            tabelBahan;
    private DefaultTableModel modelBahan;

    // ---- Tombol ----
    private JButton btnSimpan, btnBatal, btnTambahBaris, btnHapusBaris;

    private final ResepController controller;
    private final Resep            resepEdit;    // null = mode tambah
    private boolean                dataDisimpan = false;

    public FormResepDialog(Frame parent, ResepController controller, Resep resep) {
        super(parent, resep == null ? "➕ Tambah Resep" : "✏️ Edit Resep", true);
        this.controller = controller;
        this.resepEdit  = resep;
        setSize(640, 580);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(AppTheme.LIGHT_BG);

        initUI();
        loadKategori();
        if (resepEdit != null) isiForm();
    }

    // =========================================================
    //  INIT UI
    // =========================================================
    private void initUI() {
        setLayout(new BorderLayout(0, 0));

        // -- Header --
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel lbl = new JLabel(resepEdit == null ? "➕ Tambah Resep Baru" : "✏️ Edit Resep");
        lbl.setFont(AppTheme.FONT_TITLE);
        lbl.setForeground(Color.WHITE);
        header.add(lbl);
        add(header, BorderLayout.NORTH);

        // -- Isi --
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(AppTheme.LIGHT_BG);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        body.add(buildFormResep(), BorderLayout.NORTH);
        body.add(buildPanelBahan(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        // -- Footer tombol --
        add(buildFooter(), BorderLayout.SOUTH);
    }

    /** Panel atas: nama resep, porsi, kategori */
    private JPanel buildFormResep() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppTheme.LIGHT_BG);
        p.setBorder(AppTheme.panelBorder("Data Resep"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;

        // Nama Resep
        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        p.add(label("Nama Resep *"), g);
        g.gridx = 1; g.weightx = 1;
        txtNama = AppTheme.createTextField(28);
        p.add(txtNama, g);

        // Porsi
        g.gridx = 2; g.weightx = 0;
        p.add(label("Porsi *"), g);
        g.gridx = 3; g.weightx = 0.3;
        txtPorsi = AppTheme.createTextField(6);
        p.add(txtPorsi, g);

        // Kategori
        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        p.add(label("Kategori"), g);
        g.gridx = 1; g.weightx = 1;
        cmbKategori = new JComboBox<>();
        cmbKategori.setFont(AppTheme.FONT_PLAIN);
        p.add(cmbKategori, g);

        return p;
    }

    /** Panel bawah: JTable bahan + tombol tambah/hapus baris */
    private JPanel buildPanelBahan() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(AppTheme.LIGHT_BG);
        p.setBorder(AppTheme.panelBorder("Daftar Bahan  (klik sel untuk mengedit)"));

        // Model tabel EDITABLE
        modelBahan = new DefaultTableModel(
            new String[]{"Nama Bahan", "Jumlah", "Satuan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return true; }
        };

        tabelBahan = new JTable(modelBahan);
        AppTheme.styleTable(tabelBahan);
        tabelBahan = new JTable(modelBahan);
        AppTheme.styleTable(tabelBahan); // pakai default renderer agar editable terasa normal

        // Lebar kolom
        tabelBahan.getColumnModel().getColumn(0).setPreferredWidth(230);
        tabelBahan.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabelBahan.getColumnModel().getColumn(2).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(tabelBahan);
        scroll.setPreferredSize(new Dimension(0, 200));
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));
        p.add(scroll, BorderLayout.CENTER);

        // Tombol tambah / hapus baris
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnRow.setBackground(AppTheme.LIGHT_BG);
        btnTambahBaris = AppTheme.createButton("➕ Tambah Baris", AppTheme.ACCENT);
        btnHapusBaris  = AppTheme.createButton("➖ Hapus Baris",  AppTheme.DANGER);

        btnTambahBaris.addActionListener(e -> tambahBarisKosong());
        btnHapusBaris .addActionListener(e -> hapusBaristerpilih());

        btnRow.add(btnTambahBaris);
        btnRow.add(btnHapusBaris);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        p.setBackground(AppTheme.LIGHT_BG);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));

        btnSimpan = AppTheme.createButton("💾 Simpan", AppTheme.ACCENT);
        btnBatal  = AppTheme.createButton("✕ Batal",   AppTheme.TEXT_MUTED);

        btnSimpan.addActionListener(e -> actionSimpan());
        btnBatal .addActionListener(e -> dispose());

        p.add(btnSimpan);
        p.add(btnBatal);
        return p;
    }

    // =========================================================
    //  LOGIKA TABEL BAHAN
    // =========================================================

    /** Tambah satu baris kosong ke tabel bahan. */
    private void tambahBarisKosong() {
        // Hentikan editing yang sedang berjalan dulu
        if (tabelBahan.isEditing()) tabelBahan.getCellEditor().stopCellEditing();
        modelBahan.addRow(new Object[]{"", "", ""});
        // Langsung fokus ke baris baru
        int row = modelBahan.getRowCount() - 1;
        tabelBahan.setRowSelectionInterval(row, row);
        tabelBahan.editCellAt(row, 0);
        tabelBahan.requestFocusInWindow();
    }

    /** Hapus baris yang sedang dipilih di tabel bahan. */
    private void hapusBaristerpilih() {
        if (tabelBahan.isEditing()) tabelBahan.getCellEditor().stopCellEditing();
        int row = tabelBahan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang ingin dihapus!",
                "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }
        modelBahan.removeRow(row);
    }

    /** Membaca semua baris dari tabel bahan menjadi List<DetailResep>. */
    private List<DetailResep> bacaBahanDariTabel() {
        // Pastikan editing selesai sebelum membaca
        if (tabelBahan.isEditing()) tabelBahan.getCellEditor().stopCellEditing();

        List<DetailResep> list = new ArrayList<>();
        for (int i = 0; i < modelBahan.getRowCount(); i++) {
            String nama   = cellStr(i, 0);
            String jumlahStr = cellStr(i, 1);
            String satuan = cellStr(i, 2);

            if (nama.isEmpty() && jumlahStr.isEmpty() && satuan.isEmpty()) continue; // skip baris kosong
            if (nama.isEmpty()) { showRowError(i, "Nama bahan"); return null; }
            if (satuan.isEmpty()) { showRowError(i, "Satuan"); return null; }

            double jumlah;
            try { jumlah = Double.parseDouble(jumlahStr); }
            catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Jumlah pada baris " + (i + 1) + " harus berupa angka!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Jumlah pada baris " + (i + 1) + " harus lebih dari 0!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            list.add(new DetailResep(nama, jumlah, satuan));
        }
        return list;
    }

    private String cellStr(int row, int col) {
        Object val = modelBahan.getValueAt(row, col);
        return val == null ? "" : val.toString().trim();
    }

    private void showRowError(int row, String field) {
        JOptionPane.showMessageDialog(this,
            field + " pada baris " + (row + 1) + " tidak boleh kosong!",
            "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    // =========================================================
    //  LOAD DATA & ISI FORM (mode Edit)
    // =========================================================
    private void loadKategori() {
        try {
            for (Kategori k : controller.getAllKategori())
                cmbKategori.addItem(k);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal load kategori: " + e.getMessage());
        }
    }

    private void isiForm() {
        txtNama.setText(resepEdit.getNamaResep());
        txtPorsi.setText(String.valueOf(resepEdit.getPorsi()));

        // Pilih kategori yang sesuai
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).getId() == resepEdit.getIdKategori()) {
                cmbKategori.setSelectedIndex(i);
                break;
            }
        }

        // Isi tabel bahan dari DB (SwingWorker)
        new SwingWorker<List<DetailResep>, Void>() {
            @Override protected List<DetailResep> doInBackground() throws Exception {
                return controller.getBahanByResepId(resepEdit.getId());
            }
            @Override protected void done() {
                try {
                    for (DetailResep d : get()) {
                        // Format jumlah: hilangkan .0 jika angka bulat
                        String jumlahStr = d.getJumlah() % 1 == 0
                            ? String.valueOf((int) d.getJumlah())
                            : String.valueOf(d.getJumlah());
                        modelBahan.addRow(new Object[]{d.getNamaBahan(), jumlahStr, d.getSatuan()});
                    }
                } catch (InterruptedException | ExecutionException ex) {
                    JOptionPane.showMessageDialog(FormResepDialog.this,
                        "Gagal load bahan: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // =========================================================
    //  AKSI SIMPAN
    // =========================================================
    private void actionSimpan() {
        List<DetailResep> listBahan = bacaBahanDariTabel();
        if (listBahan == null) return; // ada error validasi di tabel

        Kategori kat = (Kategori) cmbKategori.getSelectedItem();
        int idKat = (kat != null) ? kat.getId() : 0;

        String pesan;
        if (resepEdit == null) {
            // MODE TAMBAH
            pesan = controller.tambahResep(
                txtNama.getText(), txtPorsi.getText(), idKat, listBahan);
        } else {
            // MODE EDIT
            pesan = controller.updateResep(
                resepEdit.getId(), txtNama.getText(), txtPorsi.getText(), idKat, listBahan);
        }

        JOptionPane.showMessageDialog(this, pesan);
        if (pesan.startsWith("✅")) {
            dataDisimpan = true;
            dispose();
        }
    }

    public boolean isDataDisimpan() { return dataDisimpan; }

    // ---- helper label ----
    private JLabel label(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(AppTheme.FONT_BOLD);
        l.setForeground(AppTheme.TEXT_DARK);
        return l;
    }
}
