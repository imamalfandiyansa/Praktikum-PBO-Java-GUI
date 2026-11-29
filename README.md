# Mini Inventory Manager — Aplikasi Manajemen Stok & Inventaris Barang (Java Swing)

## Identitas Mahasiswa

| Keterangan | Detail |
| --- | --- |
| **Nama** | Imam Alfandiyansa |
| **NIM** | L0125047 |
| **Kelas** | `[Isi Kelas Anda]` |

---

## Deskripsi Program

**Mini Inventory Manager (V2)** adalah aplikasi desktop GUI berbasis **Java Swing murni (Pure JDK)** tanpa library eksternal dengan tampilan **Soft Modern UI** (tema *Warm Alabaster*, sidebar *Muted Slate-Teal*, komponen custom `Graphics2D` anti-aliased, serta tipografi dan skala ergonomis yang nyaman di mata).

### Fitur Utama
- **Navigasi 3 Halaman (`CardLayout` + Sidebar Kiri):**
  1. **Inventaris:** Dashboard ringkasan (*Hero Overview Card* berisi Total Nilai Inventaris, Total Unit Stok, Total Jenis Barang, dan **`SegmentedStockBar`** proporsi `Aman`/`Menipis`/`Habis`), baris **Category Pill Tabs** 1 klik, live search, filter status, dan tabel inventaris modern.
  2. **Ringkasan Kategori:** Visualisasi agregasi `HashMap`/`LinkedHashMap` menggunakan grafik **`CategoryDonutChart`** anti-aliased dan grid kartu pastel per kategori yang dapat diklik untuk langsung memfilter tabel inventaris.
  3. **Stok Kritis:** Pemantauan khusus barang berstatus `Habis` (0 unit) dan `Menipis` (1–5 unit) terurut dari stok terendah dengan badge penghitung di sidebar serta tombol cepat **Restock / Edit**.
- **CRUD Data Barang via Modal Lapang (`ItemFormDialog`):** Tambah barang baru, ubah/restock barang (termasuk via *double-click* baris atau menu klik kanan), generator **Auto SKU**, validasi inline ramah, serta konfirmasi sebelum menghapus data (`SoftConfirmDialog`).
- **Tabel Interaktif (`JTable`):** Tinggi baris lega (`50px`), tanpa garis grid vertikal, hover baris lembut, badge SKU, format mata uang Rupiah (`Rp`), sorting kolom, dan **`StatusPillRenderer`** berbentuk pill pastel dengan titik warna (`• Aman`, `• Menipis`, `• Habis`).
- **Penyimpanan & Pertukaran CSV:** Auto-load otomatis dari `data/inventory.csv` saat startup, indikator perubahan belum disimpan, dialog konfirmasi simpan saat menutup aplikasi, serta aksi **Simpan CSV**, **Import CSV...**, dan **Export CSV...** via `JFileChooser`.

---

## Penerapan Materi PBO

| Materi Praktikum | Implementasi dalam Proyek | Lokasi Kelas & Method |
| --- | --- | --- |
| **CRUD & JTable** | Modal CRUD `ItemFormDialog`, konfirmasi hapus `SoftConfirmDialog`, custom `InventoryTableModel`, sorting kolom, *double-click* edit, serta custom renderer pill status & Rupiah. | `MainFrame`, `InventoryView`, `CriticalStockView`, `ItemFormDialog`, `ModernTableHelper`, `StatusPillRenderer` |
| **Simpan/Muat CSV (File I/O)** | Baca dan tulis file CSV UTF-8 menggunakan `BufferedReader` & `BufferedWriter` (`Files.newBufferedReader` / `Files.newBufferedWriter`) dengan `try-with-resources`, header CSV, serta escaping koma & tanda kutip ganda. | `CsvInventoryStorage` (`save`, `load`, `ensureParentDirectory`, `formatCsvRow`, `escapeCsvField`, `parseCsvLine`) |
| **Java Exception (Custom & Built-in)** | Custom exception `DuplicateSkuException` dan `InvalidInventoryDataException`, serta penanganan `NumberFormatException` dan `IOException` melalui validasi inline dialog & `SoftConfirmDialog` tanpa crash. | `DuplicateSkuException`, `InvalidInventoryDataException`, `InventoryManager`, `CsvInventoryStorage`, `ItemFormDialog`, `MainFrame` |
| **String Operation** | Normalisasi input (`trim`, `toUpperCase`, `replaceAll`), generator SKU otomatis (`substring`, `toUpperCase`, `String.format`), pencarian case-insensitive (`toLowerCase`, `contains`), serta parsing/escaping CSV (`split`, `replace`, `startsWith`, `endsWith`). | `InventoryManager` (`normalizeSku`, `normalizeText`, `generateAutoSku`, `searchAndFilter`), `CsvInventoryStorage` (`escapeCsvField`, `parseCsvLine`, `isQuotedField`) |
| **Collections (`ArrayList`, `HashMap`, `Comparator`)** | `List<InventoryItem>` (`ArrayList`) untuk data di memori, `Map<String, CategorySummary>` (`HashMap` & `LinkedHashMap`) untuk halaman Ringkasan Kategori, serta `Comparator` untuk pengurutan SKU dan prioritas Stok Kritis. | `InventoryManager` (`items`, `getCategorySummaries`, `getItemsSortedBySku`, `getItemsSortedByStok`, `getCriticalStockItems`) |

---

## Struktur Direktori Proyek

```text
Praktikum-PBO-Java-GUI/
├── .gitignore
├── Penugasan.txt
├── README.md
├── data/
│   └── inventory.csv
├── screenshots/
│   └── .gitkeep
└── src/
    └── com/
        └── inventory/
            ├── Main.java
            ├── exception/
            │   ├── DuplicateSkuException.java
            │   └── InvalidInventoryDataException.java
            ├── io/
            │   └── CsvInventoryStorage.java
            ├── model/
            │   └── InventoryItem.java
            ├── service/
            │   └── InventoryManager.java
            └── ui/
                ├── MainFrame.java
                ├── components/
                │   ├── CategoryDonutChart.java
                │   ├── ModernTableHelper.java
                │   ├── RoundedPanel.java
                │   ├── SearchField.java
                │   ├── SegmentedStockBar.java
                │   ├── SoftButton.java
                │   ├── SoftComboBox.java
                │   ├── SoftTextField.java
                │   └── StatusPillRenderer.java
                ├── dialogs/
                │   ├── ItemFormDialog.java
                │   └── SoftConfirmDialog.java
                ├── theme/
                │   ├── AppTheme.java
                │   └── VectorIcons.java
                └── views/
                    ├── CategorySummaryView.java
                    ├── CriticalStockView.java
                    └── InventoryView.java
```

---

## Unduh & Jalankan Cepat (GitHub Releases)

Tidak perlu melakukan kompilasi manual jika hanya ingin langsung menjalankan aplikasi. Pastikan **Java 17 atau lebih baru** (JRE/JDK) sudah terpasang.

1. Buka halaman **Releases** pada repository GitHub ini dan unduh salah satu paket rilis:
   - **`MiniInventoryManager-v1.0.0.zip`** *(Direkomendasikan)* — paket lengkap berisi `MiniInventoryManager.jar`, dataset awal `data/inventory.csv` (32 barang), skrip peluncur, dan panduan singkat.
   - **`MiniInventoryManager.jar`** — file executable JAR mandiri (otomatis membuat `data/inventory.csv` berisi 32 data bawaan di folder yang sama saat pertama kali dijalankan).
2. Jika mengunduh `.zip`, ekstrak arsip lalu jalankan aplikasi:
   - **Windows:** klik ganda `run-windows.bat`
   - **Linux / macOS:** jalankan `./run-linux-mac.sh`
3. Atau jalankan langsung lewat terminal / Command Prompt dari folder tempat file `.jar` berada:
   ```bash
   java -jar MiniInventoryManager.jar
   ```

---

## Cara Compile dan Menjalankan Program

Pastikan **JDK 11 atau lebih baru** sudah terpasang (`java -version` dan `javac -version`).

### Linux / macOS
```bash
javac -encoding UTF-8 -d out -sourcepath src src/com/inventory/Main.java
java -cp out com.inventory.Main
```

### Windows (Command Prompt / PowerShell)
```powershell
javac -encoding UTF-8 -d out -sourcepath src src\com\inventory\Main.java
java -cp out com.inventory.Main
```

---

## Screenshot GUI

> **Petunjuk:** Jalankan aplikasi, ambil minimal 2 screenshot antarmuka GUI V2, lalu simpan ke folder `screenshots/` dengan nama file berikut agar otomatis tampil di README ini.

### 1. Dashboard Inventaris Utama (Sidebar, Hero Overview, & Tabel Modern)
![Dashboard Inventaris Mini Inventory Manager](screenshots/tampilan-utama.png)
*Menampilkan navigasi sidebar Muted Slate-Teal, Hero Overview Card dengan Segmented Stock Bar, Category Pill Tabs, live search, dan tabel inventaris dengan Status Pill Badge.*

### 2. Ringkasan Kategori / Form Tambah-Edit Barang / Stok Kritis
![Ringkasan Kategori atau Form CRUD](screenshots/ringkasan-atau-crud.png)
*Menampilkan halaman Ringkasan Kategori (Donut Chart & grid kartu pastel), tampilan Stok Kritis, atau dialog modal Tambah/Edit Barang dengan Auto SKU.*
