package view;

import controller.ResepController;
import controller.ResepController.HasilHitung;
import model.DetailResep;
import model.Resep;
import util.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;

/**
 * VIEW - HitungResepDialog
 * ============================================================
 * Fitur "Hitung Resep":
 *   1. Tampilkan nama resep + porsi dasar
 *   2. User input porsi baru
 *   3. Klik Hitung → sistem menghitung ulang semua bahan
 *   4. Hasil tampil di JTable DAN JTextArea
 *
 * Rumus: jumlah_baru = jumlah_dasar × (porsi_baru / porsi_dasar)
 * ============================================================
 */
public class HitungResepDialog extends JDialog {

    private final ResepController controller;
    private final Resep            resep;

    // Input
    private JTextField txtPorsiBaru;

    // Output
    private JTable            tabelHasil;
    private DefaultTableModel modelHasil;
    private JTextArea         txtaHasil;
    private JLabel            lblInfo;

    private final DecimalFormat df = new DecimalFormat("#.##");

    public HitungResepDialog(Frame parent, ResepController controller, Resep resep) {
        super(parent, "🧮 Hitung Resep — " + resep.getNamaResep(), true);
        this.controller = controller;
        this.resep      = resep;
        setSize(560, 580);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(AppTheme.LIGHT_BG);
        initUI();
    }

    // =========================================================
    //  INIT UI
    // =========================================================
    private void initUI() {
        setLayout(new BorderLayout(0, 0));

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.WARNING);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel lblJudul = new JLabel("🧮  Kalkulator Resep");
        lblJudul.setFont(AppTheme.FONT_TITLE);
        lblJudul.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel(
            resep.getNamaResep() + "  |  Porsi Dasar: " + resep.getPorsi() + " porsi");
        lblSub.setFont(AppTheme.FONT_SMALL);
        lblSub.setForeground(new Color(0xFEF9E7));
        header.add(lblJudul, BorderLayout.CENTER);
        header.add(lblSub,   BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // --- Body ---
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(AppTheme.LIGHT_BG);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        // Panel input porsi baru
        body.add(buildInputPanel(), BorderLayout.NORTH);

        // Tab: JTable | JTextArea
        body.add(buildOutputTab(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        // Footer
        add(buildFooter(), BorderLayout.SOUTH);
    }

    /** Panel input: "Porsi Baru" + tombol Hitung */
    private JPanel buildInputPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        p.setBackground(new Color(0xFEF9E7));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xF9E79F)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        JLabel lbl = new JLabel("Masukkan porsi baru:");
        lbl.setFont(AppTheme.FONT_BOLD);

        txtPorsiBaru = AppTheme.createTextField(8);
        txtPorsiBaru.setToolTipText("Contoh: 6  atau  3.5");
        txtPorsiBaru.addActionListener(e -> actionHitung()); // Enter = hitung

        JButton btnHitung = AppTheme.createButton("🧮 Hitung", AppTheme.WARNING);

        lblInfo = new JLabel("");
        lblInfo.setFont(AppTheme.FONT_SMALL);
        lblInfo.setForeground(AppTheme.TEXT_MUTED);

        p.add(lbl);
        p.add(txtPorsiBaru);
        p.add(btnHitung);
        p.add(lblInfo);

        btnHitung.addActionListener(e -> actionHitung());
        return p;
    }

    /** JTabbedPane: Tab JTable + Tab teks ringkasan */
    private JTabbedPane buildOutputTab() {
        JTabbedPane tab = new JTabbedPane();
        tab.setFont(AppTheme.FONT_BOLD);

        // --- Tab 1: JTable ---
        modelHasil = new DefaultTableModel(
            new String[]{"#", "Nama Bahan", "Jumlah Baru", "Satuan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelHasil = new JTable(modelHasil);
        AppTheme.styleTable(tabelHasil);
        tabelHasil.getColumnModel().getColumn(0).setMaxWidth(40);
        tabelHasil.getColumnModel().getColumn(2).setPreferredWidth(100);

        JScrollPane scrollTabel = new JScrollPane(tabelHasil);
        scrollTabel.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));
        tab.addTab("📊 Tabel Hasil", scrollTabel);

        // --- Tab 2: JTextArea ---
        txtaHasil = new JTextArea();
        txtaHasil.setEditable(false);
        txtaHasil.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtaHasil.setBackground(new Color(0xF8F9FA));
        txtaHasil.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        txtaHasil.setText("← Masukkan porsi baru dan klik Hitung");

        JScrollPane scrollText = new JScrollPane(txtaHasil);
        scrollText.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));
        tab.addTab("📝 Ringkasan Teks", scrollText);

        return tab;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        p.setBackground(AppTheme.LIGHT_BG);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));
        JButton btnTutup = AppTheme.createButton("Tutup", AppTheme.TEXT_MUTED);
        btnTutup.addActionListener(e -> dispose());
        p.add(btnTutup);
        return p;
    }

    // =========================================================
    //  AKSI HITUNG
    // =========================================================

    /**
     * Memanggil controller.hitungDetailResep() dan menampilkan hasilnya
     * di JTable maupun JTextArea.
     *
     * Rumus: jumlah_baru = jumlah_dasar × (porsi_baru / porsi_dasar)
     * Contoh: 500 gram × (6 / 4) = 750 gram
     */
    private void actionHitung() {
        String porsiStr = txtPorsiBaru.getText().trim();

        // Panggil controller — semua logika hitung ada di sana
        HasilHitung hasil = controller.hitungDetailResep(resep.getId(), porsiStr);

        if (hasil.isError()) {
            JOptionPane.showMessageDialog(this, hasil.getPesanError(),
                "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Tampilkan di JTable
        modelHasil.setRowCount(0);
        int no = 1;
        StringBuilder sb = new StringBuilder();
        sb.append("Resep    : ").append(resep.getNamaResep()).append("\n");
        sb.append("Porsi    : ").append(df.format(hasil.getPorsiBaru())).append(" porsi\n");
        sb.append("─".repeat(36)).append("\n");

        for (DetailResep d : hasil.getListBahan()) {
            String jumlahStr = formatJumlah(d.getJumlah());
            modelHasil.addRow(new Object[]{no++, d.getNamaBahan(), jumlahStr, d.getSatuan()});
            // Format teks: "Ayam Potong   : 750 gram"
            sb.append(String.format("%-18s: %s %s%n",
                d.getNamaBahan(), jumlahStr, d.getSatuan()));
        }

        txtaHasil.setText(sb.toString());
        lblInfo.setText("✅ " + (no - 1) + " bahan dihitung untuk " + df.format(hasil.getPorsiBaru()) + " porsi");
    }

    /**
     * Format angka desimal: tampilkan ".5" tapi hilangkan ".0" yang tidak perlu.
     * Contoh: 750.0 → "750"  |  0.5 → "0.5"  |  1.25 → "1.25"
     */
    private String formatJumlah(double val) {
        return val % 1 == 0 ? String.valueOf((int) val) : df.format(val);
    }
}
