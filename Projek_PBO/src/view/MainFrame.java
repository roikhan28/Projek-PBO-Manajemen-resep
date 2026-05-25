package view;

import controller.ResepController;
import model.Resep;
import util.AppTheme;
import util.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * VIEW - MainFrame
 * Tampilan utama: daftar resep dalam JTable + toolbar aksi.
 * MULTITHREADING: SwingWorker untuk load data agar GUI tidak freeze.
 */
public final class MainFrame extends JFrame {

    // ---- Komponen ----
    private JTable             tabelResep;
    private DefaultTableModel  modelTabel;
    private JTextField         txtCari;
    private JLabel             lblStatus;
    private JButton            btnTambah, btnEdit, btnHapus, btnDetail, btnHitung;

    private final ResepController controller = new ResepController();

    private static final String[] KOLOM = {"ID", "Nama Resep", "Porsi", "Kategori"};

    public MainFrame() {
        initUI();
        loadData();
    }

    // =========================================================
    //  INIT UI
    // =========================================================
    private void initUI() {
        setTitle("🍳 Manajemen Resep Makanan");
        setSize(900, 640);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.LIGHT_BG);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                DBConnection.closeConnection();
            }
        });

        setLayout(new BorderLayout(0, 0));
        add(buildHeader(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
        add(buildBottom(),  BorderLayout.SOUTH);
    }

    // ---------- Header ----------
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppTheme.PRIMARY);
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel lbl = new JLabel("🍳  Manajemen Resep Makanan");
        lbl.setFont(AppTheme.FONT_TITLE);
        lbl.setForeground(Color.WHITE);

        // Baris pencarian kanan
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchPanel.setOpaque(false);
        txtCari = AppTheme.createTextField(18);
        txtCari.setToolTipText("Ketik lalu Enter untuk cari");
        JButton btnCari = AppTheme.createButton("🔍 Cari", AppTheme.INFO);
        JButton btnReset = AppTheme.createButton("✕", AppTheme.TEXT_MUTED);
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnReset);

        p.add(lbl, BorderLayout.WEST);
        p.add(searchPanel, BorderLayout.EAST);

        txtCari.addActionListener(e -> actionCari());
        btnCari.addActionListener(e  -> actionCari());
        btnReset.addActionListener(e -> loadData());
        return p;
    }

    // ---------- Tengah: tabel + sidebar tombol ----------
    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(AppTheme.LIGHT_BG);
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 6, 14));

        // Tabel
        modelTabel = new DefaultTableModel(KOLOM, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelResep = new JTable(modelTabel);
        AppTheme.styleTable(tabelResep);

        // Sembunyikan kolom ID
        tabelResep.getColumnModel().getColumn(0).setMinWidth(0);
        tabelResep.getColumnModel().getColumn(0).setMaxWidth(0);

        tabelResep.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) actionDetail();
            }
        });

        JScrollPane scroll = new JScrollPane(tabelResep);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));

        // Sidebar tombol
        JPanel sidebar = buildSidebar();

        p.add(scroll,   BorderLayout.CENTER);
        p.add(sidebar,  BorderLayout.EAST);
        return p;
    }

    private JPanel buildSidebar() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(AppTheme.LIGHT_BG);
        p.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));

        btnTambah = AppTheme.createButton("➕  Tambah",       AppTheme.ACCENT);
        btnEdit   = AppTheme.createButton("✏️  Edit",          AppTheme.INFO);
        btnHapus  = AppTheme.createButton("🗑️  Hapus",         AppTheme.DANGER);
        btnDetail = AppTheme.createButton("📋  Detail Bahan",  new Color(0x8E44AD));
        btnHitung = AppTheme.createButton("🧮  Hitung Resep",  AppTheme.WARNING);

        Dimension btnSize = new Dimension(160, 38);
        for (JButton b : new JButton[]{btnTambah, btnEdit, btnHapus, btnDetail, btnHitung}) {
            b.setMaximumSize(btnSize);
            b.setPreferredSize(btnSize);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(b);
            p.add(Box.createVerticalStrut(8));
        }

        btnTambah.addActionListener(e -> actionTambah());
        btnEdit  .addActionListener(e -> actionEdit());
        btnHapus .addActionListener(e -> actionHapus());
        btnDetail.addActionListener(e -> actionDetail());
        btnHitung.addActionListener(e -> actionHitung());
        return p;
    }

    // ---------- Bawah: status bar ----------
    private JPanel buildBottom() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppTheme.PRIMARY);
        p.setBorder(BorderFactory.createEmptyBorder(5, 16, 5, 16));
        lblStatus = new JLabel("Siap");
        lblStatus.setFont(AppTheme.FONT_SMALL);
        lblStatus.setForeground(new Color(0xBDC3C7));
        p.add(lblStatus, BorderLayout.WEST);
        return p;
    }

    // =========================================================
    //  MULTITHREADING — SwingWorker
    // =========================================================
    public void loadData() {
        lblStatus.setText("⏳ Memuat data...");

        new SwingWorker<List<Resep>, Void>() {
            @Override
            protected List<Resep> doInBackground() throws Exception {
                // Berjalan di background thread — tidak membekukan GUI
                return controller.getAllResep();
            }

            @Override
            protected void done() {
                // Berjalan di Event Dispatch Thread — aman update GUI
                try {
                    List<Resep> list = get();
                    modelTabel.setRowCount(0);
                    for (Resep r : list) {
                        modelTabel.addRow(new Object[]{
                            r.getId(), r.getNamaResep(),
                            r.getPorsi() + " porsi", r.getNamaKategori()
                        });
                    }
                    lblStatus.setText("Total: " + list.size() + " resep");
                } catch (InterruptedException | ExecutionException ex) {
                    lblStatus.setText("❌ Gagal load data");
                    JOptionPane.showMessageDialog(MainFrame.this,
                        "Gagal memuat data:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // =========================================================
    //  ACTIONS
    // =========================================================
    private void actionTambah() {
        FormResepDialog dlg = new FormResepDialog(this, controller, null);
        dlg.setVisible(true);
        if (dlg.isDataDisimpan()) loadData();
    }

    private void actionEdit() {
        int row = tabelResep.getSelectedRow();
        if (row < 0) { warn("Pilih resep yang ingin diedit!"); return; }
        int id = (int) modelTabel.getValueAt(row, 0);
        try {
            Resep r = controller.getResepById(id);
            if (r == null) { warn("Data tidak ditemukan."); return; }
            FormResepDialog dlg = new FormResepDialog(this, controller, r);
            dlg.setVisible(true);
            if (dlg.isDataDisimpan()) loadData();
        } catch (SQLException e) {
            error("Gagal membuka data: " + e.getMessage());
        }
    }

    private void actionHapus() {
        int row = tabelResep.getSelectedRow();
        if (row < 0) { warn("Pilih resep yang ingin dihapus!"); return; }
        int    id   = (int)    modelTabel.getValueAt(row, 0);
        String nama = (String) modelTabel.getValueAt(row, 1);
        int ok = JOptionPane.showConfirmDialog(this,
            "Hapus resep \"" + nama + "\"?\n(Semua bahan juga akan terhapus)",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            String msg = controller.hapusResep(id, nama);
            JOptionPane.showMessageDialog(this, msg);
            if (msg.startsWith("✅")) loadData();
        }
    }

    private void actionDetail() {
        int row = tabelResep.getSelectedRow();
        if (row < 0) { warn("Pilih resep untuk melihat detail!"); return; }
        int id = (int) modelTabel.getValueAt(row, 0);
        try {
            Resep r = controller.getResepById(id);
            if (r == null) return;
            new DetailResepDialog(this, controller, r).setVisible(true);
        } catch (SQLException e) { error(e.getMessage()); }
    }

    private void actionHitung() {
        int row = tabelResep.getSelectedRow();
        if (row < 0) { warn("Pilih resep untuk dihitung!"); return; }
        int id = (int) modelTabel.getValueAt(row, 0);
        try {
            Resep r = controller.getResepById(id);
            if (r == null) return;
            new HitungResepDialog(this, controller, r).setVisible(true);
        } catch (SQLException e) { error(e.getMessage()); }
    }

    private void actionCari() {
        String kw = txtCari.getText().trim().toLowerCase();
        if (kw.isEmpty()) { loadData(); return; }
        // Filter tabel secara lokal (tidak perlu query DB lagi)
        new SwingWorker<List<Resep>, Void>() {
            @Override protected List<Resep> doInBackground() throws Exception {
                return controller.getAllResep();
            }
            @Override protected void done() {
                try {
                    modelTabel.setRowCount(0);
                    int count = 0;
                    for (Resep r : get()) {
                        if (r.getNamaResep().toLowerCase().contains(kw) ||
                            r.getNamaKategori().toLowerCase().contains(kw)) {
                            modelTabel.addRow(new Object[]{
                                r.getId(), r.getNamaResep(),
                                r.getPorsi() + " porsi", r.getNamaKategori()
                            });
                            count++;
                        }
                    }
                    lblStatus.setText("Ditemukan: " + count + " resep untuk \"" + kw + "\"");
                } catch (InterruptedException | ExecutionException ex) { error(ex.getMessage()); }
            }
        }.execute();
    }

    // ---- Helper ----
    private void warn(String msg)  { JOptionPane.showMessageDialog(this, msg, "Perhatian", JOptionPane.WARNING_MESSAGE); }
    private void error(String msg) { JOptionPane.showMessageDialog(this, msg, "Error",     JOptionPane.ERROR_MESSAGE);   }
}
