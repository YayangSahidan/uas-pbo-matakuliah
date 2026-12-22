package uas_nim;

import java.sql.SQLException;
import uas_nim.dao.MataKuliahDAO;

/**
 * Uji: database tidak bisa dihubungi. Versi awal Koneksi mengembalikan null
 * sehingga tombol Tambah/Edit/Hapus berhenti dengan NullPointerException.
 *
 * Jalankan dengan alamat database yang sengaja salah, contoh:
 *   java -Ddb.url=jdbc:mysql://localhost:1/db_akademik -cp build/classes:build/test/classes:lib/mysql-connector-j-9.5.0.jar uas_nim.UjiKoneksiGagal
 *
 * @author yayangsahidan
 */
public class UjiKoneksiGagal {

    public static void main(String[] args) {
        try {
            new MataKuliahDAO().semua();
            System.out.println("GAGAL | koneksi ke alamat salah justru berhasil");
            System.exit(1);
        } catch (SQLException e) {
            boolean jelas = e.getMessage().startsWith("Tidak bisa terhubung ke database");
            System.out.println((jelas ? "LULUS" : "GAGAL") + " | SQLException tertangkap: " + e.getMessage().split("\n")[0]);
            System.exit(jelas ? 0 : 1);
        } catch (RuntimeException e) {
            System.out.println("GAGAL | " + e.getClass().getSimpleName());
            System.exit(1);
        }
    }
}
