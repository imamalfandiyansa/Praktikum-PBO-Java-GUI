# Mini Inventory Manager — Aplikasi Manajemen Stok & Inventaris Barang (Java Swing)

## Identitas Mahasiswa

| Keterangan | Detail |
| --- | --- |
| **Nama** | Imam Alfandiyansa |
| **NIM** | L0125047 |
| **Kelas** | `[Isi Kelas Anda]` |

---

## Deskripsi Program

**Mini Inventory Manager** adalah aplikasi desktop GUI berbasis **Java Swing murni (Pure JDK)** tanpa library eksternal untuk mengelola data stok dan inventaris barang secara interaktif.

### Fitur Utama
- **CRUD Data Barang Lengkap:** Tambah, tampilkan, ubah, dan hapus data barang (`SKU`, `Nama Barang`, `Kategori`, `Stok`, `Harga Satuan`) dilengkapi fitur **Auto SKU** berdasarkan kategori terpilih dan tombol **Bersihkan** form.
- **Tabel Interaktif (`JTable`):** Menampilkan daftar inventaris beserta `Total Nilai` otomatis dalam format Rupiah (`Rp`), pewarnaan status stok (`Aman`, `Menipis`, `Habis`) menggunakan custom `TableCellRenderer`, pengurutan kolom (klik header tabel), serta seleksi baris untuk mengisi form secara otomatis.
- **Dashboard Statistik & Ringkasan Kategori:** 4 kartu ringkasan real-time (*Total Jenis Barang*, *Total Unit Stok*, *Total Nilai Inventaris*, dan *Stok Menipis / Habis*) serta dialog **Ringkasan Kategori** berbasis `HashMap`/`LinkedHashMap`.
- **Live Search & Filter:** Pencarian real-time berdasarkan potongan `SKU` atau `Nama Barang` (case-insensitive) yang dapat dikombinasikan dengan filter **Kategori** dan **Status Stok**.
- **Penyimpanan & Pertukaran CSV:** Auto-load otomatis dari `data/inventory.csv` saat startup, **Simpan CSV**, **Export CSV...**, dan **Import CSV...** menggunakan `JFileChooser` dengan penanganan karakter koma dan tanda kutip ganda.

---

## Penerapan Materi PBO

| Materi Praktikum | Implementasi dalam Proyek | Lokasi Kelas & Method |
| --- | --- | --- |
| **CRUD & JTable** | Form input CRUD, custom `AbstractTableModel`, sorting kolom, seleksi baris, serta custom renderer status stok (`Aman`/`Menipis`/`Habis`) dan mata uang Rupiah. | `MainFrame` (`handleCreateItem`, `handleUpdateItem`, `handleDeleteItem`, `InventoryTableModel`), `StatusCellRenderer` (`getTableCellRendererComponent`) |
| **Simpan/Muat CSV (File I/O)** | Baca dan tulis file CSV berencoding UTF-8 menggunakan `BufferedReader` & `BufferedWriter` (`Files.newBufferedReader` / `Files.newBufferedWriter`) dengan `try-with-resources`, header CSV, serta escaping koma & tanda kutip ganda. | `CsvInventoryStorage` (`save`, `load`, `ensureParentDirectory`, `formatCsvRow`, `escapeCsvField`, `parseCsvLine`) |
| **Java Exception (Custom & Built-in)** | Custom exception `DuplicateSkuException` dan `InvalidInventoryDataException`, serta penanganan `NumberFormatException` dan `IOException` dengan dialog error `JOptionPane` agar aplikasi tidak crash. | `DuplicateSkuException`, `InvalidInventoryDataException`, `InventoryManager` (`addItem`, `updateItem`, `validateFields`), `CsvInventoryStorage` (`load`), `MainFrame` |
| **String Operation** | Normalisasi input (`trim`, `toUpperCase`, `replaceAll`), generator SKU otomatis (`substring`, `toUpperCase`, `String.format`), pencarian case-insensitive (`toLowerCase`, `contains`), serta parsing/escaping CSV (`split`, `replace`, `startsWith`, `endsWith`). | `InventoryManager` (`normalizeSku`, `normalizeText`, `generateAutoSku`, `searchAndFilter`), `CsvInventoryStorage` (`escapeCsvField`, `parseCsvLine`, `isQuotedField`) |
| **Collections (`ArrayList`, `HashMap`, `Comparator`)** | `List<InventoryItem>` (`ArrayList`) untuk penyimpanan data di memori, `Map<String, CategorySummary>` (`HashMap` & `LinkedHashMap`) untuk agregasi per kategori, dan `Comparator` untuk pengurutan item. | `InventoryManager` (`items`, `getCategorySummaries`, `getItemsSortedBySku`, `getItemsSortedByStok`) |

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
                └── StatusCellRenderer.java
```

---

## Cara Compile dan Menjalankan Program

Pastikan **JDK 11 atau lebih baru** sudah terpasang (`java -version` dan `javac -version`).

### Linux / macOS
```bash
javac -d out -sourcepath src src/com/inventory/Main.java
java -cp out com.inventory.Main
```

### Windows (Command Prompt / PowerShell)
```powershell
javac -d out -sourcepath src src\com\inventory\Main.java
java -cp out com.inventory.Main
```

---

## Screenshot GUI

> **Petunjuk:** Jalankan aplikasi, ambil minimal 2 screenshot antarmuka GUI, lalu simpan ke folder `screenshots/` dengan nama file berikut agar otomatis tampil di README ini.

### 1. Tampilan Utama Aplikasi (Tabel Inventaris & Dashboard Ringkasan)
![Tampilan Utama Mini Inventory Manager](screenshots/tampilan-utama.png)
*Menampilkan header, 4 kartu statistik ringkasan, form input CRUD, tabel inventaris berwarna sesuai status stok, dan action bar CSV.*

### 2. Fitur Pencarian/Filter, Ringkasan Kategori, atau Proses CRUD/CSV
![Ringkasan Kategori atau Proses CRUD](screenshots/ringkasan-atau-crud.png)
*Menampilkan dialog Ringkasan Inventaris per Kategori, hasil live search/filter, atau proses update/export data CSV.*
