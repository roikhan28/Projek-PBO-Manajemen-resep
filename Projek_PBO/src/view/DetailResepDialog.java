package view;

import controller.ResepController;
import model.DetailResep;
import model.Resep;
import util.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * VIEW - DetailResepDialog
 * Menampilkan detail lengkap satu resep beserta tabel bahannya.
 * MULTITHREADING: SwingWorker untuk load bahan.
 */
public class DetailResepDialog extends JDialog {

    private final ResepController controller;
    private final Resep            resep;
    private JTable            tabelBahan;
    private DefaultTableModel modelBahan;
    private JLabel            lblLoading;

    public DetailResepDialog(Frame parent, ResepController controller, Resep resep) {
        super(parent, "📋 Detail Resep", true);
        this.controller = controller;
        this.resep      = resep;
        setSize(520, 500);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(AppTheme.LIGHT_BG);
        initUI();
        loadBahan();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x8E44AD));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel lblNama = new JLabel("📋  " + resep.getNamaResep());
        lblNama.setFont(AppTheme.FONT_TITLE);
        lblNama.setForeground(Color.WHITE);
        JLabel lblInfo = new JLabel(
            "Kategori: " + resep.getNamaKategori() + "   |   Porsi Dasar: " + resep.getPorsi() + " porsi");
        lblInfo.setFont(AppTheme.FONT_SMALL);
        lblInfo.setForeground(new Color(0xE8DAEF));
        header.add(lblNama, BorderLayout.CENTER);
        header.add(lblInfo, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Tabel bahan
        modelBahan = new DefaultTableModel(
            new String[]{"#", "Nama Bahan", "Jumlah", "Satuan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelBahan = new JTable(modelBahan);
        AppTheme.styleTable(tabelBahan);
        tabelBahan.getColumnModel().getColumn(0).setMaxWidth(40);

        JScrollPane scroll = new JScrollPane(tabelBahan);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setBackground(AppTheme.LIGHT_BG);
        body.setBorder(BorderFactory.createEmptyBorder(12, 14, 8, 14));

        lblLoading = new JLabel("⏳ Memuat bahan...", SwingConstants.CENTER);
        lblLoading.setFont(AppTheme.FONT_PLAIN);
        lblLoading.setForeground(AppTheme.TEXT_MUTED);

        body.add(new JLabel(" "), BorderLayout.NORTH); // spacer kecil
        body.add(scroll, BorderLayout.CENTER);
        body.add(lblLoading, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        footer.setBackground(AppTheme.LIGHT_BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));
        JButton btnTutup = AppTheme.createButton("Tutup", AppTheme.TEXT_MUTED);
        btnTutup.addActionListener(e -> dispose());
        footer.add(btnTutup);
        add(footer, BorderLayout.SOUTH);
    }

    private void loadBahan() {
        new SwingWorker<List<DetailResep>, Void>() {
            @Override protected List<DetailResep> doInBackground() throws Exception {
                return controller.getBahanByResepId(resep.getId());
            }
            @Override protected void done() {
                try {
                    int no = 1;
                    for (DetailResep d : get()) {
                        String jumlahStr = d.getJumlah() % 1 == 0
                            ? String.valueOf((int) d.getJumlah())
                            : String.valueOf(d.getJumlah());
                        modelBahan.addRow(new Object[]{no++, d.getNamaBahan(), jumlahStr, d.getSatuan()});
                    }
                    lblLoading.setVisible(false);
                } catch (InterruptedException | ExecutionException ex) {
                    lblLoading.setText("❌ Gagal memuat bahan");
                }
            }
        }.execute();
    }
}
