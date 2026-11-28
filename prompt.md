# Prompt Pengembangan Aplikasi: Mini Inventory Manager (Java Swing)

Bertindaklah sebagai Senior Java Software Engineer. Kerjakan proyek praktikum Pemrograman Berorientasi Objek (PBO) pada repositori lokal ini sesuai seluruh ketentuan di file `Penugasan.txt`.

> **Catatan Penting Repositori:**
> - Jangan menghapus atau mengubah isi file `Penugasan.txt`.
> - Perbarui file `README.md` sesuai spesifikasi di bagian akhir prompt ini.

---

## 1. Tujuan & Gambaran Program

Bangun aplikasi desktop GUI bernama **Mini Inventory Manager (Aplikasi Manajemen Stok & Inventaris Barang)** menggunakan **Java Swing murni (Pure JDK)** tanpa dependensi library eksternal (tanpa Maven/Gradle, tanpa JavaFX, tanpa library pihak ketiga) agar proyek dapat langsung dikompilasi dan dijalankan menggunakan `javac` dan `java` standar.

Aplikasi ini digunakan untuk mengelola data stok barang secara interaktif dalam bentuk tabel, memantau status ketersediaan stok secara otomatis, melihat ringkasan inventaris per kategori, serta menyimpan dan memuat data dari file CSV.

---

## 2. Teknologi & Batasan Teknis

- **Bahasa:** Java (kompatibel dengan JDK 11 ke atas).
- **GUI Framework:** Java Swing (`javax.swing.*`, `java.awt.*`) pure JDK.
- **Tampilan:** Gunakan `Nimbus` Look & Feel (dengan fallback ke System Look & Feel) serta penataan layout, warna, padding, dan tipografi yang bersih dan modern.
- **Arsitektur:** Terapkan prinsip OOP yang baik (enkapsulasi, pemisahan tanggung jawab / layered architecture: `model`, `exception`, `io`, `service`, `ui`).

---

## 3. Struktur Proyek yang Diharapkan

```text
Praktikum-PBO-Java-GUI/
├── Penugasan.txt                  # Jangan diubah/dihapus
├── README.md                      # Diperbarui sesuai spesifikasi
├── data/
│   └── inventory.csv              # Data awal (sample 6-8 barang) agar langsung siap demo
├── screenshots/
│   └── .gitkeep                   # Tempat menyimpan minimal 2 screenshot GUI
└── src/
    └── com/
        └── inventory/
            ├── Main.java
            ├── model/
            │   └── InventoryItem.java
            ├── exception/
            │   ├── DuplicateSkuException.java
            │   └── InvalidInventoryDataException.java
            ├── io/
            │   └── CsvInventoryStorage.java
            ├── service/
            │   └── InventoryManager.java
            └── ui/
                ├── MainFrame.java
                └── StatusCellRenderer.java
```

---

## 4. Spesifikasi Data & Fitur Fungsional

### A. Model Data (`InventoryItem`)
Setiap barang memiliki atribut:
1. `sku` (`String`) — Kode unik barang (contoh: `ELK-001`, `ATK-002`).
2. `namaBarang` (`String`) — Nama barang.
3. `kategori` (`String`) — Pilihan kategori: `Elektronik`, `ATK`, `Makanan & Minuman`, `Peralatan`, `Lainnya`.
4. `stok` (`int`) — Jumlah stok (`>= 0`).
5. `hargaSatuan` (`double`) — Harga per unit (`> 0`).

Atribut turunan (method di model):
- `getTotalNilai()` → mengembalikan `stok * hargaSatuan`.
- `getStatusStok()`:
  - `"Habis"` jika `stok == 0`
  - `"Menipis"` jika `stok >= 1 && stok <= 5`
  - `"Aman"` jika `stok > 5`

### B. Fitur CRUD & Tabel (`JTable`)
1. **Create (Tambah Barang):**
   - Form input untuk SKU, Nama Barang, Kategori (`JComboBox`), Stok, dan Harga Satuan.
   - Sediakan tombol **"Auto SKU"** yang secara otomatis membuat kode SKU unik berdasarkan kategori terpilih (misal kategori `Elektronik` → `ELK-001`, `ATK` → `ATK-001`, dst.).
2. **Read (Tampil Data dalam Tabel):**
   - Menampilkan kolom: `SKU`, `Nama Barang`, `Kategori`, `Stok`, `Harga Satuan`, `Total Nilai`, `Status Stok`.
   - Format mata uang Rupiah (contoh: `Rp 150.000`) pada kolom harga dan total nilai.
   - Gunakan custom `TableCellRenderer` (`StatusCellRenderer`) untuk mewarnai kolom `Status Stok`:
     - `Aman` → teks/aksen hijau
     - `Menipis` → teks/aksen oranye/kuning gelap
     - `Habis` → teks/aksen merah
   - Mendukung pengurutan kolom (klik header tabel) dan klik baris untuk mengisi form otomatis.
3. **Update (Ubah Barang):**
   - Pilih baris di tabel → data terisi ke form → pengguna mengubah data → klik tombol **"Update"** untuk memperbarui data.
   - Saat mode edit/update, tangani validasi agar tidak bentrok dengan SKU milik barang lain.
4. **Delete (Hapus Barang):**
   - Pilih baris di tabel → klik tombol **"Hapus"** → tampilkan dialog konfirmasi (`JOptionPane.showConfirmDialog`) sebelum menghapus data.
5. **Reset Form:**
   - Tombol **"Bersihkan"** untuk mengosongkan form dan membatalkan seleksi baris tabel.

### C. Fitur Pencarian, Filter & Ringkasan
- **Live Search:** Kolom pencarian untuk mencari barang berdasarkan potongan `SKU` atau `Nama Barang` secara real-time (case-insensitive).
- **Filter Kategori & Status:** Dropdown filter berdasarkan `Semua Kategori` / kategori tertentu dan `Semua Status` / `Aman` / `Menipis` / `Habis`.
- **Dashboard Ringkasan (Panel Atas):** Menampilkan 4 kartu statistik yang selalu update otomatis:
  1. Total Jenis Barang
  2. Total Unit Stok
  3. Total Nilai Inventaris (Rp)
  4. Jumlah Barang Menipis / Habis
- **Dialog/Panel Ringkasan per Kategori:** Tombol **"Ringkasan Kategori"** yang menampilkan rincian jumlah jenis barang, total unit stok, dan total nilai per kategori dalam dialog/tabel ringkas (memanfaatkan `HashMap`).

### D. Fitur CSV & File I/O
- **Auto-Load saat Startup:** Saat aplikasi dibuka, otomatis memuat data dari `data/inventory.csv`. Jika file belum ada, buat folder `data/` secara otomatis tanpa error.
- **Simpan ke CSV:** Tombol **"Simpan CSV"** untuk menyimpan seluruh data saat ini ke `data/inventory.csv` dengan notifikasi sukses.
- **Export CSV...:** Tombol menggunakan `JFileChooser` agar pengguna bisa menyimpan data ke lokasi/nama file `.csv` pilihan sendiri.
- **Import CSV...:** Tombol menggunakan `JFileChooser` untuk memuat data dari file `.csv` eksternal, dengan penanganan error yang aman jika isi CSV tidak valid.

---

## 5. Penerapan Wajib Materi Praktikum

Pastikan seluruh materi pada `Penugasan.txt` diterapkan secara nyata, jelas, dan bersih di dalam kode:

1. **File I/O Operation (`CsvInventoryStorage.java`):**
   - Gunakan `BufferedReader` & `BufferedWriter` (`Files.newBufferedReader` / `Files.newBufferedWriter` dengan encoding `UTF-8`) menggunakan blok `try-with-resources`.
   - Sertakan header CSV: `SKU,Nama Barang,Kategori,Stok,Harga Satuan`.
   - Tangani escaping karakter koma (`,`) dan tanda kutip ganda (`"`) agar format CSV tetap valid meskipun nama barang mengandung koma.

2. **Java Exception (`exception/` & validasi di `service/` serta `ui/`):**
   - Buat minimal 2 custom exception:
     - `DuplicateSkuException`: dilempar saat menambahkan/mengubah barang dengan SKU yang sudah digunakan barang lain.
     - `InvalidInventoryDataException`: dilempar saat input kosong, format SKU tidak valid, stok negatif (`< 0`), harga `<= 0`, atau baris file CSV korup.
   - Tangani `NumberFormatException` dan `IOException` dengan baik, lalu tampilkan pesan kesalahan yang informatif ke pengguna melalui `JOptionPane.showMessageDialog` (`ERROR_MESSAGE`). Aplikasi tidak boleh crash.

3. **String Operation (minimal 1, terapkan beberapa secara natural):**
   - Normalisasi input menggunakan `trim()`, `toUpperCase()`, dan `replaceAll("\\s+", " ")`.
   - Generator kode SKU otomatis menggunakan `substring()`, `toUpperCase()`, dan `String.format()`.
   - Pencarian barang secara case-insensitive menggunakan `toLowerCase()` dan `contains()`.
   - Parsing dan escaping data CSV menggunakan `split()`, `replace()`, `startsWith()`, dan `endsWith()`.

4. **Collections (`InventoryManager.java`):**
   - `List<InventoryItem>` / `ArrayList<InventoryItem>` sebagai penyimpanan utama data inventaris di memori.
   - `Map<String, CategorySummary>` / `HashMap<String, Integer>` (atau `LinkedHashMap`) untuk menghitung agregasi jumlah item, total stok, dan total nilai per kategori.
   - `Comparator` untuk pengurutan daftar item (misal berdasarkan SKU atau stok).

---

## 6. Panduan Desain UI/UX (Java Swing)

- Ukuran jendela awal sekitar `1180 x 700` piksel, tampil di tengah layar (`setLocationRelativeTo(null)`), dan dapat di-resize dengan rapi.
- Susunan layout yang direkomendasikan:
  - **Atas (North):** Header bar berwarna navy/slate gelap dengan judul aplikasi & subjudul, diikuti 4 kartu ringkasan statistik dengan border lembut.
  - **Kiri (West):** Panel Form Input & Tombol Aksi CRUD (`Tambah`, `Update`, `Hapus`, `Bersihkan`, dan `Auto SKU`) yang tertata rapi menggunakan `GridBagLayout` dengan label jelas dan padding nyaman.
  - **Tengah (Center):** Toolbar Pencarian + Filter Kategori + Filter Status di bagian atas, diikuti `JTable` dalam `JScrollPane` dengan tinggi baris proporsional (`rowHeight` sekitar 28–30px) dan warna baris selang-seling (zebra striping).
  - **Bawah (South):** Action bar untuk operasi file (`Simpan CSV`, `Export CSV`, `Import CSV`, `Ringkasan Kategori`) dan status bar kecil di sebelah kanan yang menampilkan lokasi file aktif / status terakhir (contoh: `"Data berhasil dimuat: 7 barang"`).

---

## 7. Data Sample Awal (`data/inventory.csv`)

Buat file `data/inventory.csv` berisi 6–8 contoh data barang yang realistis dan beragam (mencakup status `Aman`, `Menipis`, dan `Habis` serta beberapa kategori berbeda) agar saat aplikasi pertama kali dijalankan, tabel dan statistik langsung terlihat hidup dan siap diambil screenshot-nya.

---

## 8. Pembaruan File `README.md`

Perbarui `README.md` di root repository dengan struktur rapi berbahasa Indonesia yang memuat seluruh ketentuan `Penugasan.txt`:

1. **Judul Proyek:** Mini Inventory Manager — Aplikasi Manajemen Stok & Inventaris Barang (Java Swing)
2. **Identitas Mahasiswa:**
   - **Nama:** Imam Alfandiyansa
   - **NIM:** L0125047
   - **Kelas:** `[Isi Kelas Anda]`
3. **Deskripsi Program:** Penjelasan singkat tentang fungsi aplikasi dan fitur-fitur utamanya (CRUD, Tabel, CSV, Filter/Search, Ringkasan Kategori).
4. **Penerapan Materi PBO:** Tabel/daftar singkat yang memetakan lokasi kelas/method untuk setiap syarat tugas:
   - CRUD & JTable
   - Simpan/Muat CSV (File I/O)
   - Java Exception (Custom & Built-in)
   - String Operation
   - Collections (`ArrayList`, `HashMap`)
5. **Struktur Direktori Proyek**
6. **Cara Compile dan Menjalankan Program** via terminal (untuk Linux/macOS dan Windows):
   ```bash
   javac -d out -sourcepath src src/com/inventory/Main.java
   java -cp out com.inventory.Main
   ```
7. **Screenshot GUI (Minimal 2 Gambar):**
   Sertakan bagian khusus dengan placeholder markdown image yang mengarah ke folder `screenshots/` (beserta keterangan singkat gambar apa yang perlu diambil):
   - `screenshots/tampilan-utama.png` (Tampilan utama aplikasi dengan tabel inventaris & dashboard ringkasan)
   - `screenshots/ringkasan-atau-crud.png` (Tampilan fitur pencarian/filter, dialog ringkasan kategori, atau proses update/export CSV)

---

## 9. Verifikasi & Pengujian Sebelum Selesai

Setelah selesai menulis seluruh kode dan file pendukung:
1. Kompilasi seluruh kode sumber dengan `javac -d out -sourcepath src src/com/inventory/Main.java` dan pastikan **0 error**.
2. Jalankan pengujian verifikasi singkat (headless/non-GUI melalui kelas test sementara atau unit check yang bersih, lalu hapus jika tidak diperlukan atau simpan di folder `test/`) untuk memverifikasi:
   - Tambah, ubah, dan hapus data berfungsi benar.
   - `DuplicateSkuException` benar-benar dilempar saat SKU duplikat.
   - `InvalidInventoryDataException` benar-benar dilempar saat stok negatif/input kosong.
   - Auto-generate SKU dan pencarian string bekerja dengan tepat.
   - Ringkasan per kategori menggunakan `HashMap` menghasilkan angka yang akurat.
   - Simpan ke CSV dan muat ulang dari CSV mempertahankan seluruh data secara utuh (termasuk nama barang yang mengandung koma).
3. Pastikan file `Penugasan.txt` tetap utuh dan tidak ada file sampah/build artifact (`.class` di folder `out/`) yang lupa masuk `.gitignore`. Tambahkan `.gitignore` untuk mengabaikan `out/` dan `*.class`.
4. Berikan ringkasan singkat di akhir mengenai file yang dibuat, hasil kompilasi & pengujian, serta langkah cepat bagi pengguna untuk menjalankan GUI dan menambahkan 2 screenshot ke `README.md`.