package util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * UTIL - AppTheme
 * Konstanta warna dan helper styling agar tampilan konsisten.
 */
public class AppTheme {

    // Palet warna modern (biru teal)
    public static final Color PRIMARY       = new Color(0x2C3E50);  // header gelap
    public static final Color ACCENT        = new Color(0x1ABC9C);  // hijau teal
    public static final Color ACCENT_DARK   = new Color(0x16A085);
    public static final Color DANGER        = new Color(0xE74C3C);
    public static final Color WARNING       = new Color(0xF39C12);
    public static final Color INFO          = new Color(0x3498DB);
    public static final Color LIGHT_BG      = new Color(0xF5F6FA);
    public static final Color WHITE         = Color.WHITE;
    public static final Color TABLE_ALT     = new Color(0xF0F4F8);
    public static final Color TEXT_DARK     = new Color(0x2C3E50);
    public static final Color TEXT_MUTED    = new Color(0x7F8C8D);
    public static final Color BORDER_COLOR  = new Color(0xDDE1E7);

    // Font Segoe UI (fallback ke SansSerif jika tidak tersedia)
    public static final Font FONT_TITLE  = new Font("Segoe UI Emoji", Font.BOLD,  20);
    public static final Font FONT_BOLD   = new Font("Segoe UI Emoji", Font.BOLD,  13);
    public static final Font FONT_PLAIN  = new Font("Segoe UI Emoji", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI Emoji", Font.PLAIN, 11);
    public static final Font FONT_TABLE  = new Font("Segoe UI Emoji", Font.PLAIN, 12);

    /** Membuat tombol bergaya dengan warna latar. */
    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setRolloverEnabled(true);
        
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        // Efek hover sederhana
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(bg.darker());
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    /** Membuat JTextField dengan border modern. */
    public static JTextField createTextField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(FONT_PLAIN);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    /** Styling JTable agar tampil rapi. */
    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(0xD5EEF9));
        table.setSelectionForeground(TEXT_DARK);
        table.setBackground(WHITE);

        // Header tabel
        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setFont(FONT_BOLD);
        header.setBackground(PRIMARY);
        header.setForeground(WHITE);
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setPreferredSize(new Dimension(0, 36));
        
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int col) {

        JLabel lbl = (JLabel) super.getTableCellRendererComponent(
            table, value, isSelected, hasFocus, row, col);

        lbl.setBackground(PRIMARY);
        lbl.setForeground(WHITE);
        lbl.setFont(FONT_BOLD);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        return lbl;
    }
});

        // Zebra striping (baris selang-seling)
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!sel) setBackground(row % 2 == 0 ? WHITE : TABLE_ALT);
                return this;
            }
        });
    }

    /** Border dengan warna garis bawah aksen. */
    public static Border panelBorder(String title) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            title,
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            FONT_BOLD, TEXT_DARK
        );
    }
}
