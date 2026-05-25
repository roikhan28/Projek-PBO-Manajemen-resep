
import view.MainFrame;

import javax.swing.*;

/**
 * ENTRY POINT - Main.java
 *
 * CARA SETUP DI NETBEANS:
 * 1. File > New Project > Java > Java Application
 * 2. Nama project: ResepProApp
 * 3. Copy semua file .java ke package masing-masing
 * 4. Klik kanan Libraries > Add JAR > pilih mysql-connector-java-X.X.X.jar
 * 5. Klik kanan project > Properties > Run > Main Class: Main
 * 6. Jalankan resep_pro_db.sql di phpMyAdmin
 * 7. Tekan F6 (Run)
 */
public class Main {
    public static void main(String[] args) {
        // Jalankan GUI di Event Dispatch Thread — wajib untuk Swing
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            new MainFrame().setVisible(true);
        });
    }
}
