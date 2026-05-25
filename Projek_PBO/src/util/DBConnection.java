package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * UTIL - DBConnection
 * Singleton untuk mengelola satu koneksi ke MySQL.
 */
public class DBConnection {

    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "resep_pro_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";          // kosong = default XAMPP

    private static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
        + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";

    private static Connection conn = null;

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "Driver MySQL tidak ditemukan.\n" +
                    "Tambahkan mysql-connector-java.jar ke Libraries project!", e);
            }
        }
        return conn;
    }

    public static void closeConnection() {
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
