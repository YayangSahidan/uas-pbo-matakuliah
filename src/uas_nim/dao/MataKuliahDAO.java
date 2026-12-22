package uas_nim.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import uas_nim.Koneksi;
import uas_nim.model.MataKuliah;

/**
 * Data Access Object: satu-satunya kelas yang menjalankan SQL ke tabel matakuliah.
 * Semua query memakai PreparedStatement agar input pengguna tidak bisa
 * mengubah perintah SQL (aman dari SQL injection).
 *
 * @author yayangsahidan
 */
public class MataKuliahDAO {

    /** Dilempar saat Kode MK yang ditambahkan sudah ada di database. */
    public static class KodeDuplikatException extends SQLException {
        public KodeDuplikatException(String kode) {
            super("Kode MK " + kode + " sudah dipakai.");
        }
    }

    public List<MataKuliah> semua() throws SQLException {
        String sql = "SELECT kode_mk, nama_mk, sks, semester FROM matakuliah ORDER BY kode_mk ASC";
        Connection c = Koneksi.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return keDaftar(rs);
        }
    }

    public List<MataKuliah> cari(String kataKunci) throws SQLException {
        String sql = "SELECT kode_mk, nama_mk, sks, semester FROM matakuliah "
                + "WHERE kode_mk LIKE ? OR nama_mk LIKE ? ORDER BY kode_mk ASC";
        String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        Connection c = Koneksi.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                return keDaftar(rs);
            }
        }
    }

    public void tambah(MataKuliah mk) throws SQLException {
        mk.validasi();
        String sql = "INSERT INTO matakuliah (kode_mk, nama_mk, sks, semester) VALUES (?, ?, ?, ?)";
        Connection c = Koneksi.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, mk.getKodeMk());
            ps.setString(2, mk.getNamaMk());
            ps.setInt(3, mk.getSks());
            ps.setInt(4, mk.getSemester());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new KodeDuplikatException(mk.getKodeMk());
        } catch (SQLException e) {
            // Sebagian driver/server melaporkan kunci ganda dengan kode 1062 tanpa subclass di atas
            if (e.getErrorCode() == 1062) {
                throw new KodeDuplikatException(mk.getKodeMk());
            }
            throw e;
        }
    }

    /** Mengubah nama, SKS, dan semester. Kode MK adalah primary key dan tidak diubah. */
    public boolean ubah(MataKuliah mk) throws SQLException {
        mk.validasi();
        String sql = "UPDATE matakuliah SET nama_mk = ?, sks = ?, semester = ? WHERE kode_mk = ?";
        Connection c = Koneksi.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, mk.getNamaMk());
            ps.setInt(2, mk.getSks());
            ps.setInt(3, mk.getSemester());
            ps.setString(4, mk.getKodeMk());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean hapus(String kodeMk) throws SQLException {
        String sql = "DELETE FROM matakuliah WHERE kode_mk = ?";
        Connection c = Koneksi.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeMk);
            return ps.executeUpdate() == 1;
        }
    }

    private List<MataKuliah> keDaftar(ResultSet rs) throws SQLException {
        List<MataKuliah> hasil = new ArrayList<>();
        while (rs.next()) {
            hasil.add(new MataKuliah(
                    rs.getString("kode_mk"),
                    rs.getString("nama_mk"),
                    rs.getInt("sks"),
                    rs.getInt("semester")));
        }
        return hasil;
    }
}
