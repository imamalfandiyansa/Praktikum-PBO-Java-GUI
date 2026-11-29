# Tugas: Perbanyak & Perbarui Dataset Inventaris dengan Harga Realistis di Indonesia

Bertindaklah sebagai Senior Java Engineer.

Tampilan UI/UX aplikasi **Mini Inventory Manager** sudah berjalan dengan baik. Sekarang saya ingin memperkaya isi data inventaris agar lebih banyak (dari 8 item menjadi **32 item**), realistis sesuai produk dan harga pasar di Indonesia (dalam Rupiah), serta terdistribusi merata di seluruh kategori dan status stok agar tabel, fitur scroll, filter, pencarian, grafik ringkasan kategori, dan halaman stok kritis terlihat hidup dan representatif.

> **Aturan Keras:**
>
> * Jangan mengubah desain UI/UX atau merusak fitur backend yang sudah berjalan baik.
> * Pastikan format CSV tetap kompatibel penuh dengan parser/writer CSV yang sudah ada (termasuk *quoting/escaping* untuk nama barang yang mengandung tanda koma).
> * Pastikan tidak ada masalah *integer overflow* pada kalkulasi **Total Nilai Inventaris** (gunakan `long` atau `double` saat menjumlahkan `stok * hargaSatuan` untuk seluruh barang).
> * **Jangan `git commit` / `git push` otomatis** agar saya bisa mengecek hasilnya terlebih dahulu.

## Langkah 1: Audit File CSV & Seed Data Default

1. Periksa file penyimpanan aktif `data/inventory.csv` (cek header kolom, pemisah, urutan kolom, dan aturan quoting).
2. Periksa seluruh kode sumber di `src/com/inventory/` untuk menemukan lokasi pembuatan **data awal (seed/default data)** yang digunakan ketika file `data/inventory.csv` belum ada atau kosong.
3. Periksa tipe data perhitungan total nilai (`getTotalNilai()`, `getTotalInventoryValue()`, ringkasan kategori, dll.) untuk memastikan tidak terjadi overflow jika total nilai mencapai puluhan hingga ratusan juta Rupiah.

## Langkah 2: Perbarui `data/inventory.csv` & Seed Data Default (32 Barang Realistis Indonesia)

Ganti isi `data/inventory.csv` **dan** sinkronkan method generator data default di kode Java menggunakan daftar **32 barang** berikut yang sudah dibagi merata ke 5 kategori (`Elektronik`, `ATK`, `Makanan & Minuman`, `Peralatan`, `Lainnya`) dengan proporsi status **20 Aman**, **7 Menipis**, dan **5 Habis**:

### 1. Kategori: `Elektronik` (7 item)

| Kode SKU | Nama Barang | Kategori | Stok | Harga Satuan (Rp) | Status Otomatis |
| :--- | :--- | :--- | :---: | :---: | :--- |
| `ELK-001` | Mouse Wireless Logitech M331 | Elektronik | 18 | 245000 | Aman |
| `ELK-002` | Keyboard Mechanical RGB, Switch Blue | Elektronik | 4 | 485000 | Menipis |
| `ELK-003` | Monitor LED 24 Inch Full HD | Elektronik | 0 | 1650000 | Habis |
| `ELK-004` | Flashdisk Sandisk Ultra 64GB USB 3.0 | Elektronik | 25 | 85000 | Aman |
| `ELK-005` | SSD NVMe M.2 512GB Gen3 | Elektronik | 3 | 620000 | Menipis |
| `ELK-006` | Headset Gaming Over-Ear Mikrofon | Elektronik | 11 | 275000 | Aman |
| `ELK-007` | Kabel HDMI 2.0 Braided, Panjang 2 Meter | Elektronik | 14 | 55000 | Aman |

### 2. Kategori: `ATK` (7 item)

| Kode SKU | Nama Barang | Kategori | Stok | Harga Satuan (Rp) | Status Otomatis |
| :--- | :--- | :--- | :---: | :---: | :--- |
| `ATK-001` | Kertas HVS Sinar Dunia A4 80gsm (1 Rim) | ATK | 32 | 56000 | Aman |
| `ATK-002` | Spidol Whiteboard Snowman Hitam | ATK | 3 | 10500 | Menipis |
| `ATK-003` | Pulpen Standard AE7 Hitam (1 Lusin) | ATK | 20 | 26000 | Aman |
| `ATK-004` | Buku Catatan Hardcover A5, 100 Lembar | ATK | 15 | 28000 | Aman |
| `ATK-005` | Stapler HD-10 Kangaro Besi | ATK | 0 | 22000 | Habis |
| `ATK-006` | Map Binder Bantex A4 Ring 25mm | ATK | 9 | 42000 | Aman |
| `ATK-007` | Tinta Printer Epson 003 Hitam Original | ATK | 4 | 92000 | Menipis |

### 3. Kategori: `Makanan & Minuman` (6 item)

| Kode SKU | Nama Barang | Kategori | Stok | Harga Satuan (Rp) | Status Otomatis |
| :--- | :--- | :--- | :---: | :---: | :--- |
| `MKN-001` | Kopi Arabika Gayo, Kemasan 250g | Makanan & Minuman | 14 | 68000 | Aman |
| `MKN-002` | Air Mineral Galon 19 Liter (Isi Ulang) | Makanan & Minuman | 22 | 21000 | Aman |
| `MKN-003` | Teh Celup Sariwangi Asli (Isi 50) | Makanan & Minuman | 18 | 14500 | Aman |
| `MKN-004` | Susu UHT Full Cream 1 Liter | Makanan & Minuman | 5 | 19500 | Menipis |
| `MKN-005` | Biskuit Malkist Crackers Kaleng 400g | Makanan & Minuman | 0 | 32000 | Habis |
| `MKN-006` | Gula Pasir Gulaku Premium 1 kg | Makanan & Minuman | 16 | 17500 | Aman |

### 4. Kategori: `Peralatan` (6 item)

| Kode SKU | Nama Barang | Kategori | Stok | Harga Satuan (Rp) | Status Otomatis |
| :--- | :--- | :--- | :---: | :---: | :--- |
| `PRL-001` | Obeng Set Presisi Tekiro 24-in-1 | Peralatan | 0 | 125000 | Habis |
| `PRL-002` | Tang Kombinasi Tekiro 7 Inch | Peralatan | 8 | 65000 | Aman |
| `PRL-003` | Meteran Gulung 5 Meter Anti Slip | Peralatan | 12 | 35000 | Aman |
| `PRL-004` | Kunci L Set Hexagonal 9 Pcs | Peralatan | 4 | 78000 | Menipis |
| `PRL-005` | Lakban Bening Daimaru 48mm (1 Roll) | Peralatan | 28 | 14000 | Aman |
| `PRL-006` | Solder Listrik 40W + Dudukan Besi | Peralatan | 7 | 58000 | Aman |

### 5. Kategori: `Lainnya` (6 item)

| Kode SKU | Nama Barang | Kategori | Stok | Harga Satuan (Rp) | Status Otomatis |
| :--- | :--- | :--- | :---: | :---: | :--- |
| `LNY-001` | Kotak Penyimpanan Shinpo Container 30L | Lainnya | 9 | 89000 | Aman |
| `LNY-002` | Kabel Roll Stop Kontak Uticon 4 Lubang | Lainnya | 11 | 95000 | Aman |
| `LNY-003` | Tisu Wajah Paseo 250 Sheets 2-Ply | Lainnya | 24 | 16500 | Aman |
| `LNY-004` | Lampu LED Philips 12W Putih Cool Daylight | Lainnya | 3 | 38000 | Menipis |
| `LNY-005` | Baterai Alkaline ABC AA (Isi 6 Pcs) | Lainnya | 19 | 24000 | Aman |
| `LNY-006` | Tempat Sampah Injak Plastik 15 Liter | Lainnya | 0 | 72000 | Habis |

> **Catatan Format CSV:** Pastikan nama barang yang memiliki tanda koma (seperti `"Keyboard Mechanical RGB, Switch Blue"`, `"Kabel HDMI 2.0 Braided, Panjang 2 Meter"`, `"Buku Catatan Hardcover A5, 100 Lembar"`, dan `"Kopi Arabika Gayo, Kemasan 250g"`) diapit tanda kutip ganda (`"..."`) di `data/inventory.csv` agar terparsing dengan akurat.

## Langkah 3: Kompilasi & Verifikasi Menyeluruh

1. Compile ulang seluruh proyek (`javac -encoding UTF-8 -d bin ...`) dan pastikan **0 error**.
2. Jalankan smoke test / uji baca-tulis `data/inventory.csv` lewat kode atau test kecil sementara (hapus file test sementara jika tidak dipakai) untuk memverifikasi:
   * Seluruh **32 barang** berhasil dimuat tanpa error/exception.
   * Nama barang yang mengandung koma terbaca utuh tanpa bergeser kolom.
   * Distribusi status tepat: **20 Aman**, **7 Menipis**, **5 Habis** (total **12 barang stok kritis**).
   * Total jenis barang, total unit stok, dan total nilai inventaris (format Rupiah) terhitung akurat tanpa overflow.
   * Fitur **Auto SKU** tetap menghasilkan nomor urut berikutnya dengan benar (misal `ELK-008`, `ATK-008`, `MKN-007`, `PRL-007`, `LNY-007`).
   * Jika file `data/inventory.csv` di-simpan ulang (round-trip save & load), seluruh 32 data tetap konsisten.

## Ringkasan Output yang Diharapkan di Akhir Sesi

Setelah selesai, tampilkan ringkasan singkat berisi:
1. Daftar file yang diperbarui (`data/inventory.csv` dan file seed data Java).
2. Statistik ringkas hasil verifikasi baca data (jumlah jenis barang, total unit stok, total nilai inventaris, dan rincian jumlah Aman / Menipis / Habis).
3. Konfirmasi hasil kompilasi dan perintah menjalankan aplikasi.