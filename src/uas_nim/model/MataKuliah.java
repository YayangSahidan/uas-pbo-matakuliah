package uas_nim.model;

/**
 * Model (entity) satu baris tabel matakuliah.
 * Aturan validasi disimpan di sini agar form dan DAO memakai aturan yang sama.
 *
 * @author yayangsahidan
 */
public class MataKuliah {

    public static final int MAKS_KODE = 10;   // sama dengan varchar(10) di database
    public static final int MAKS_NAMA = 100;  // sama dengan varchar(100) di database
    public static final int SKS_MIN = 1;
    public static final int SKS_MAKS = 6;
    public static final int SEMESTER_MIN = 1;
    public static final int SEMESTER_MAKS = 8;

    private final String kodeMk;
    private final String namaMk;
    private final int sks;
    private final int semester;

    public MataKuliah(String kodeMk, String namaMk, int sks, int semester) {
        this.kodeMk = kodeMk == null ? "" : kodeMk.trim().toUpperCase();
        this.namaMk = namaMk == null ? "" : namaMk.trim();
        this.sks = sks;
        this.semester = semester;
    }

    /**
     * Membuat objek dari teks input form. Melempar IllegalArgumentException
     * dengan pesan yang bisa langsung ditampilkan ke pengguna.
     */
    public static MataKuliah dariInput(String kode, String nama, String sksTeks, String semesterTeks) {
        int sks = keAngka(sksTeks, "SKS");
        int semester = keAngka(semesterTeks, "Semester");
        MataKuliah mk = new MataKuliah(kode, nama, sks, semester);
        mk.validasi();
        return mk;
    }

    private static int keAngka(String teks, String label) {
        try {
            return Integer.parseInt(teks == null ? "" : teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka.");
        }
    }

    /** Melempar IllegalArgumentException bila ada data yang tidak valid. */
    public void validasi() {
        if (kodeMk.isEmpty()) {
            throw new IllegalArgumentException("Kode MK wajib diisi.");
        }
        if (kodeMk.length() > MAKS_KODE) {
            throw new IllegalArgumentException("Kode MK maksimal " + MAKS_KODE + " karakter.");
        }
        if (namaMk.isEmpty()) {
            throw new IllegalArgumentException("Nama MK wajib diisi.");
        }
        if (namaMk.length() > MAKS_NAMA) {
            throw new IllegalArgumentException("Nama MK maksimal " + MAKS_NAMA + " karakter.");
        }
        if (sks < SKS_MIN || sks > SKS_MAKS) {
            throw new IllegalArgumentException("SKS harus " + SKS_MIN + " sampai " + SKS_MAKS + ".");
        }
        if (semester < SEMESTER_MIN || semester > SEMESTER_MAKS) {
            throw new IllegalArgumentException("Semester harus " + SEMESTER_MIN + " sampai " + SEMESTER_MAKS + ".");
        }
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public int getSks() {
        return sks;
    }

    public int getSemester() {
        return semester;
    }
}
