package uas_nim;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Satu koneksi MySQL yang dipakai bersama.
 *
 * Nilai bawaan cocok untuk MAMP di macOS (port 8889, user root, password root).
 * Untuk XAMPP atau server lain, ubah lewat environment variable atau opsi JVM:
 *   DB_URL  / -Ddb.url   (contoh: jdbc:mysql://localhost:3306/db_akademik)
 *   DB_USER / -Ddb.user
 *   DB_PASS / -Ddb.pass
 *
 * @author yayangsahidan
 */
public class Koneksi {

    private static final String URL = setelan("db.url", "DB_URL", "jdbc:mysql://localhost:8889/db_akademik");
    private static final String USER = setelan("db.user", "DB_USER", "root");
    private static final String PASS = setelan("db.pass", "DB_PASS", "root");

    private static Connection conn;

    private Koneksi() {
    }

    /**
     * Mengembalikan koneksi yang aktif. Tidak pernah mengembalikan null:
     * bila database tidak bisa dihubungi, SQLException dilempar dengan pesan yang jelas.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed() || !conn.isValid(2)) {
            try {
                conn = DriverManager.getConnection(URL, USER, PASS);
            } catch (SQLException e) {
                conn = null;
                // Pesan singkat untuk pengguna; detail driver tetap ada di cause (untuk log).
                throw new SQLException("Tidak bisa terhubung ke database (" + URL + ").\n"
                        + "Pastikan MySQL menyala dan database db_akademik sudah diimpor.", e);
            }
        }
        return conn;
    }

    private static String setelan(String properti, String env, String bawaan) {
        String nilai = System.getProperty(properti);
        if (nilai == null || nilai.isBlank()) {
            nilai = System.getenv(env);
        }
        return (nilai == null || nilai.isBlank()) ? bawaan : nilai;
    }
}
