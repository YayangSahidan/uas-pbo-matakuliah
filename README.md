# Data Mata Kuliah (Java Swing + MySQL)

Aplikasi desktop untuk mengelola data mata kuliah: menampilkan, mencari, menambah, mengubah, dan menghapus data pada tabel `matakuliah` di database MySQL `db_akademik`.

Dibuat untuk UAS mata kuliah **Pemrograman Berorientasi Objek**, Prodi Sistem Informasi, ITB STIKOM Bali.
Oleh **Yayang Sahidan** (240030013), individu.

![Daftar mata kuliah](docs/screenshots/app-daftar.png)

## Fitur

| Fitur | Cara pakai |
|---|---|
| Tampil data | Semua mata kuliah tampil saat aplikasi dibuka, urut Kode MK |
| Cari | Ketik di kolom **Search**; mencari di Kode MK dan Nama MK sambil mengetik |
| Tambah | Tombol **Add Data**, isi Kode MK, Nama MK, SKS, Semester |
| Edit | Pilih baris lalu **Edit** (atau klik dua kali baris). Kode MK tidak bisa diubah karena primary key |
| Hapus | Pilih baris lalu **Delete**, konfirmasi dulu sebelum dihapus |

Aturan data (dicek sebelum ke database):

- Kode MK wajib, maksimal 10 karakter, disimpan dalam huruf besar, tidak boleh dobel
- Nama MK wajib, maksimal 100 karakter
- SKS berupa angka 1 sampai 6
- Semester berupa angka 1 sampai 8

![Hasil pencarian](docs/screenshots/app-cari.png)

## Struktur kode (OOP)

```
src/uas_nim/
├── UAS_NIM.java          Main-Class JAR, membuka form
├── Matakuliah.java       Form Swing (tampilan dan event tombol)
├── Matakuliah.form       File GUI builder NetBeans
├── Koneksi.java          Satu koneksi MySQL yang dipakai bersama
├── model/MataKuliah.java Model data + aturan validasi
└── dao/MataKuliahDAO.java Semua query SQL (PreparedStatement)
test/uas_nim/
├── UjiFungsional.java    14 skenario uji ke database nyata
└── UjiKoneksiGagal.java  Uji saat database tidak bisa dihubungi
database/db_akademik.sql  Struktur tabel + 8 baris data contoh
lib/                      MySQL Connector/J 9.5.0
```

Form hanya mengurus tampilan. SQL hanya ada di `MataKuliahDAO`, dan aturan data hanya ada di `MataKuliah`, jadi aturan yang sama berlaku untuk form maupun uji.

## Cara menjalankan

1. Nyalakan MySQL (MAMP, XAMPP, atau MySQL server).
2. Impor database: buka phpMyAdmin, pilih **Import**, lalu pilih `database/db_akademik.sql`. Atau lewat terminal:
   ```bash
   mysql -u root -p < database/db_akademik.sql
   ```
3. Buka folder ini di NetBeans (**File > Open Project**), lalu **Run Project** (F6).

Setelan koneksi bawaan cocok untuk MAMP di macOS: `jdbc:mysql://localhost:8889/db_akademik`, user `root`, password `root`.
Untuk XAMPP (port 3306, password kosong), isi lewat opsi JVM di **Project Properties > Run > VM Options**:

```
-Ddb.url=jdbc:mysql://localhost:3306/db_akademik -Ddb.user=root -Ddb.pass=
```

Atau lewat environment variable `DB_URL`, `DB_USER`, `DB_PASS`.

Tanpa NetBeans (dari folder proyek):

```bash
mkdir -p build/classes
javac -cp lib/mysql-connector-j-9.5.0.jar -d build/classes $(find src -name '*.java')
java -cp build/classes:lib/mysql-connector-j-9.5.0.jar uas_nim.UAS_NIM
```

Di Windows ganti `:` menjadi `;` pada `-cp`.

## Pengujian

Syarat: `database/db_akademik.sql` sudah diimpor. Data uji memakai kode berawalan `UJI` dan dihapus lagi di akhir uji.

```bash
mkdir -p build/classes build/test/classes
javac -cp lib/mysql-connector-j-9.5.0.jar -d build/classes $(find src -name '*.java')
javac -cp build/classes:lib/mysql-connector-j-9.5.0.jar -d build/test/classes $(find test -name '*.java')
java -cp build/classes:build/test/classes:lib/mysql-connector-j-9.5.0.jar uas_nim.UjiFungsional
java -Ddb.url=jdbc:mysql://localhost:1/db_akademik -cp build/classes:build/test/classes:lib/mysql-connector-j-9.5.0.jar uas_nim.UjiKoneksiGagal
```

Hasil terakhir (22 Desember 2026, MariaDB 10.11, Java 21): **14/14 skenario lulus**, dan uji koneksi gagal lulus.

| No | Butir uji | Kondisi uji | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| 1 | Tampil data | Buka aplikasi setelah impor SQL | 8 baris data contoh tampil urut kode | Lulus |
| 2 | Pencarian | Kata kunci "basis" (huruf kecil) | 1 hasil: CTH201 Basis Data | Lulus |
| 3 | Pencarian | Kata kunci kode "CTH3" | 2 hasil semester 3 | Lulus |
| 4 | Tambah data | Kode UJI01, nama, SKS 3, semester 5 | Data tersimpan dan bisa dicari | Lulus |
| 5 | Tambah data | Kode UJI01 dimasukkan lagi | Ditolak: "Kode MK UJI01 sudah dipakai" | Lulus |
| 6 | Validasi | SKS diisi "tiga" | Ditolak: SKS harus berupa angka | Lulus |
| 7 | Validasi | SKS 0 dan SKS 7 | Ditolak: SKS harus 1 sampai 6 | Lulus |
| 8 | Validasi | Semester 9 | Ditolak: Semester harus 1 sampai 8 | Lulus |
| 9 | Validasi | Kode 11 karakter | Ditolak: Kode MK maksimal 10 karakter | Lulus |
| 10 | Validasi | Nama MK hanya spasi | Ditolak: Nama MK wajib diisi | Lulus |
| 11 | Edit data | UJI01 diubah: nama baru, SKS 2, semester 6 | Perubahan tersimpan | Lulus |
| 12 | Keamanan input | Pencarian `' OR '1'='1` | Dibaca sebagai teks: 0 hasil, bukan semua data | Lulus |
| 13 | Keamanan input | Nama MK berisi tanda kutip: Jum'at | Tersimpan apa adanya | Lulus |
| 14 | Hapus data | Hapus UJI01 dan UJI03 | Data hilang, data contoh tetap 8 | Lulus |

Saat database mati, aplikasi menampilkan pesan yang jelas dan tidak berhenti mendadak:

![Pesan saat database tidak bisa dihubungi](docs/screenshots/app-db-mati.png)

## Catatan revisi (Desember 2026)

Versi yang dikumpulkan saat UAS (Januari 2026) diperbaiki untuk portofolio:

- **JAR tidak membuka jendela**: `main()` di `UAS_NIM` (Main-Class) kosong. Sekarang membuka form `Matakuliah`.
- **Crash saat database mati**: `Koneksi` dulu mengembalikan `null`, sehingga tombol Tambah, Edit, dan Hapus berhenti dengan `NullPointerException`. Sekarang `SQLException` dengan pesan jelas.
- **OOP**: SQL dipindah dari form ke `MataKuliahDAO`, dan aturan data ke model `MataKuliah`.
- **Validasi**: rentang SKS dan semester, panjang kode dan nama, serta Kode MK dobel.
- **Pemakaian**: klik baris tidak lagi memunculkan popup (klik dua kali untuk edit), sel tabel tidak bisa diedit langsung, kolom Nama MK lebih lebar.
- **Proyek**: path library MySQL tidak lagi menunjuk ke folder Downloads di laptop, folder `build/` dan `dist/` tidak ikut repo, dan `javac.source` diturunkan ke 17 agar bisa dibuka di JDK 17 atau lebih baru.
- **Database**: ditambah 8 baris data contoh. Collation diganti `utf8mb4_unicode_ci` (dulu `utf8mb4_0900_ai_ci`, yang hanya ada di MySQL 8) agar bisa diimpor juga di MariaDB/XAMPP.

Data contoh di `db_akademik.sql` adalah data fiktif untuk uji coba (kode berawalan `CTH`), bukan kurikulum resmi.

## Lisensi pihak ketiga

`lib/mysql-connector-j-9.5.0.jar` adalah MySQL Connector/J dari Oracle (GPLv2 dengan Universal FOSS Exception). Teks lisensinya ada di dalam file JAR tersebut (`LICENSE`).
