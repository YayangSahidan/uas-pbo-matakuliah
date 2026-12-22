package uas_nim;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import uas_nim.dao.MataKuliahDAO;
import uas_nim.model.MataKuliah;

/**
 * Uji fungsional (black box) untuk validasi dan operasi CRUD + pencarian ke database nyata.
 * Tidak memakai JUnit agar bisa dijalankan tanpa library tambahan.
 *
 * Syarat: database/db_akademik.sql sudah diimpor (8 baris data contoh).
 * Data uji memakai kode berawalan "UJI" dan dihapus lagi di akhir.
 *
 * Jalankan dari folder proyek (lihat README):
 *   java -cp build/classes:build/test/classes:lib/mysql-connector-j-9.5.0.jar uas_nim.UjiFungsional
 *
 * @author yayangsahidan
 */
public class UjiFungsional {

    private interface Langkah {
        String jalankan() throws Exception; // kembalikan null bila lulus, atau alasan gagal
    }

    private static final List<String[]> HASIL = new ArrayList<>();
    private static int no = 0;

    private static void uji(String butir, String kondisi, String harapan, Langkah langkah) {
        no++;
        String status;
        String catatan;
        try {
            String gagal = langkah.jalankan();
            status = gagal == null ? "LULUS" : "GAGAL";
            catatan = gagal == null ? "" : gagal;
        } catch (Exception e) {
            status = "GAGAL";
            catatan = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        HASIL.add(new String[]{String.valueOf(no), butir, kondisi, harapan, status, catatan});
        System.out.printf("%2d | %-6s | %s | %s -> %s %s%n", no, status, butir, kondisi, harapan, catatan);
    }

    private static String ditolak(Runnable r, String potonganPesan) {
        try {
            r.run();
            return "tidak ditolak";
        } catch (IllegalArgumentException e) {
            return e.getMessage().contains(potonganPesan) ? null : "pesan: " + e.getMessage();
        }
    }

    public static void main(String[] args) throws Exception {
        MataKuliahDAO dao = new MataKuliahDAO();
        // Bersihkan sisa uji sebelumnya
        for (MataKuliah mk : dao.cari("UJI")) {
            if (mk.getKodeMk().startsWith("UJI")) dao.hapus(mk.getKodeMk());
        }

        uji("Tampil data", "Buka aplikasi setelah impor SQL", "8 baris data contoh tampil urut kode",
                () -> {
                    List<MataKuliah> d = dao.semua();
                    if (d.size() != 8) return "jumlah " + d.size();
                    return d.get(0).getKodeMk().equals("CTH101") && d.get(7).getKodeMk().equals("CTH402") ? null : "urutan salah";
                });
        uji("Pencarian", "Kata kunci \"basis\" (huruf kecil)", "1 hasil: CTH201 Basis Data",
                () -> {
                    List<MataKuliah> d = dao.cari("basis");
                    return d.size() == 1 && d.get(0).getKodeMk().equals("CTH201") ? null : "hasil " + d.size();
                });
        uji("Pencarian", "Kata kunci kode \"CTH3\"", "2 hasil semester 3",
                () -> dao.cari("CTH3").size() == 2 ? null : "hasil " + dao.cari("CTH3").size());
        uji("Tambah data", "Kode UJI01, nama, SKS 3, semester 5", "Data tersimpan dan bisa dicari",
                () -> {
                    dao.tambah(MataKuliah.dariInput("uji01", "Mata Kuliah Uji", "3", "5"));
                    List<MataKuliah> d = dao.cari("UJI01");
                    return d.size() == 1 && d.get(0).getSemester() == 5 ? null : "tidak ditemukan";
                });
        uji("Tambah data", "Kode UJI01 dimasukkan lagi", "Ditolak: \"Kode MK UJI01 sudah dipakai\"",
                () -> {
                    try {
                        dao.tambah(MataKuliah.dariInput("UJI01", "Duplikat", "2", "1"));
                        return "duplikat tersimpan";
                    } catch (MataKuliahDAO.KodeDuplikatException e) {
                        return e.getMessage().contains("sudah dipakai") ? null : e.getMessage();
                    }
                });
        uji("Validasi", "SKS diisi \"tiga\"", "Ditolak: SKS harus berupa angka",
                () -> ditolak(() -> MataKuliah.dariInput("UJI02", "X", "tiga", "1"), "SKS harus berupa angka"));
        uji("Validasi", "SKS 0 dan SKS 7", "Ditolak: SKS harus 1 sampai 6",
                () -> {
                    String a = ditolak(() -> MataKuliah.dariInput("UJI02", "X", "0", "1"), "SKS harus 1 sampai 6");
                    return a != null ? a : ditolak(() -> MataKuliah.dariInput("UJI02", "X", "7", "1"), "SKS harus 1 sampai 6");
                });
        uji("Validasi", "Semester 9", "Ditolak: Semester harus 1 sampai 8",
                () -> ditolak(() -> MataKuliah.dariInput("UJI02", "X", "3", "9"), "Semester harus 1 sampai 8"));
        uji("Validasi", "Kode 11 karakter", "Ditolak: Kode MK maksimal 10 karakter",
                () -> ditolak(() -> MataKuliah.dariInput("UJI0123456X", "X", "3", "1"), "maksimal 10"));
        uji("Validasi", "Nama MK hanya spasi", "Ditolak: Nama MK wajib diisi",
                () -> ditolak(() -> MataKuliah.dariInput("UJI02", "   ", "3", "1"), "Nama MK wajib diisi"));
        uji("Edit data", "UJI01 diubah: nama baru, SKS 2, semester 6", "Perubahan tersimpan",
                () -> {
                    boolean ok = dao.ubah(MataKuliah.dariInput("UJI01", "Mata Kuliah Uji Revisi", "2", "6"));
                    MataKuliah m = dao.cari("UJI01").get(0);
                    return ok && m.getSks() == 2 && m.getSemester() == 6 && m.getNamaMk().endsWith("Revisi") ? null : "tidak berubah";
                });
        uji("Keamanan input", "Pencarian ' OR '1'='1", "Dibaca sebagai teks: 0 hasil, bukan semua data",
                () -> dao.cari("' OR '1'='1").isEmpty() ? null : "hasil " + dao.cari("' OR '1'='1").size());
        uji("Keamanan input", "Nama MK berisi tanda kutip: Jum'at", "Tersimpan apa adanya",
                () -> {
                    dao.tambah(MataKuliah.dariInput("UJI03", "Kelas Jum'at", "1", "1"));
                    return dao.cari("UJI03").get(0).getNamaMk().equals("Kelas Jum'at") ? null : "teks berubah";
                });
        uji("Hapus data", "Hapus UJI01 dan UJI03", "Data hilang, data contoh tetap 8",
                () -> {
                    boolean a = dao.hapus("UJI01"), b = dao.hapus("UJI03");
                    return a && b && dao.cari("UJI").isEmpty() && dao.semua().size() == 8 ? null : "masih ada";
                });

        // Uji terakhir: koneksi gagal harus menghasilkan pesan jelas, bukan NullPointerException.
        // Dijalankan terpisah lewat argumen "koneksi-gagal" karena setelan koneksi dibaca saat kelas dimuat.
        System.out.println();
        long lulus = HASIL.stream().filter(h -> h[4].equals("LULUS")).count();
        System.out.println("Ringkasan: " + lulus + "/" + HASIL.size() + " skenario lulus");
        if (lulus != HASIL.size()) System.exit(1);
    }
}
