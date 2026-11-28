# Tugas: Perbaikan Skala Tampilan (HiDPI / Full Screen), Proporsi Layout & Dialog Tambah/Edit Barang

Bertindaklah sebagai Senior Java Swing Engineer dan UI/UX Craftsman.

Tampilan V2 aplikasi **Mini Inventory Manager** secara estetika (warna soft, kartu, badge, dan struktur navigasi) sudah bagus, namun setelah diuji langsung ditemukan beberapa masalah ergonomi dan layout yang wajib diperbaiki:

1. **Tampilan Terlalu Kecil Saat Full Screen (Masalah Skala HiDPI / Layar Resolusi Tinggi):**
   - Pada layar beresolusi tinggi (khususnya Linux/desktop HiDPI di mana JVM sering gagal membaca *fractional scaling* OS sehingga `GraphicsConfiguration` melaporkan `scaleX = 1.0`), seluruh elemen UI (font, sidebar, tabel, tombol, ikon, dan dialog) dirender dalam piksel fisik mentah. Akibatnya, saat jendela di-maximize/full screen, seluruh tampilan terlihat sangat kecil, renggang, dan melelahkan mata.
2. **Jendela Dialog `Tambah Barang Baru` / `Edit Barang` Terlalu Kecil & Ada Bug Layout:**
   - Ukuran dialog modal terasa terlalu kecil/sempit di layar.
   - Komponen `SoftComboBox` (`Kategori *`) terlihat gepeng/lebih pendek dibandingkan `SoftTextField` di atas dan bawahnya.
   - Teks pada kotak informasi **`Aturan Status Stok Otomatis`** terpotong di sebelah kanan (`... • Aman (>`).
3. **Proporsi Kolom Tabel & Area Full Screen:**
   - Pada mode non-full screen, kolom `Nama Barang` masih sedikit memotong nama barang yang agak panjang (`...`).
   - Pada mode full screen di layar lebar, jarak antar kolom terasa terlalu jauh/kosong secara horizontal.

> **Aturan Keras:**
> - Tetap **100% Pure JDK Java Swing** (tanpa library eksternal/FlatLaf/JavaFX).
> - **Jangan merusak estetika soft modern** yang sudah ada dan **jangan merusak backend** (`model`, `service`, `io`, `exception`, maupun seluruh syarat `Penugasan.txt`).
> - **Jangan `git commit` / `git push` otomatis** agar saya bisa meninjau ulang tampilannya dulu.

---

## Langkah 1: Audit Kode UI Saat Ini

Baca terlebih dahulu seluruh file di:
- `src/com/inventory/Main.java`
- `src/com/inventory/ui/theme/` (`AppTheme.java`, `VectorIcons.java`)
- `src/com/inventory/ui/components/` (`SoftComboBox.java`, `SoftTextField.java`, `SearchField.java`, `SoftButton.java`, `RoundedPanel.java`, `SegmentedStockBar.java`, `CategoryDonutChart.java`, `ModernTableHelper.java`, `StatusPillRenderer.java`)
- `src/com/inventory/ui/dialogs/` (`ItemFormDialog.java`, `SoftConfirmDialog.java` / dialog lainnya)
- `src/com/inventory/ui/views/` (`InventoryView.java`, `CategorySummaryView.java`, `CriticalStockView.java`)
- `src/com/inventory/ui/MainFrame.java`

---

## Langkah 2: Implementasi Sistem Adaptive HiDPI Scaling di `AppTheme.java`

Bangun mekanisme scaling terpusat yang bekerja konsisten di Linux (GNOME/KDE/Wayland/X11), Windows, maupun macOS **tanpa bergantung pada keberhasilan scaling OS ke JVM**:

1. **Font Antialiasing di `Main.java`:**
   - Pada baris paling awal di `main()` sebelum membuat komponen Swing apa pun, pastikan properti rendering font halus aktif:
     - `System.setProperty("awt.useSystemAAFontSettings", "on");`
     - `System.setProperty("swing.aatext", "true");`
2. **Kalkulasi `UI_SCALE` Otomatis di `AppTheme.java`:**
   - Buat method `AppTheme.initScale(GraphicsConfiguration gc)` yang dipanggil **sebelum** `MainFrame` atau komponen UI apa pun diinisiasi.
   - Cek apakah pengguna memberi override manual lewat `-Dapp.uiScale=<angka>` (misal `1.5`). Jika ada dan valid (`0.8` s.d. `2.5`), pakai nilai tersebut.
   - Jika tidak ada override manual, baca `Rectangle screenBounds = gc.getBounds()` dan `double jvmScale = gc.getDefaultTransform().getScaleX()`:
     - Jika JVM **belum** menerapkan HiDPI scaling (`jvmScale <= 1.05`):
       - Hitung skala ergonomis berdasarkan lebar layar logis (`screenWidth = screenBounds.width`):
         - `screenWidth >= 3200` (layar 4K unscaled) → `UI_SCALE = 1.80`
         - `screenWidth >= 2400` (layar QHD 2560p / 2.8K unscaled) → `UI_SCALE = 1.45`
         - `screenWidth >= 1900` (layar FHD 1080p unscaled) → `UI_SCALE = 1.15`
         - `screenWidth < 1900` → `UI_SCALE = 1.0`
     - Jika JVM **sudah** menerapkan HiDPI scaling (`jvmScale > 1.05`):
       - Gunakan `UI_SCALE = 1.0` (atau `1.05` jika perlu sedikit lega) agar **tidak terjadi double-scaling** yang membuat UI kebesaran.
3. **Helper Scaling Terpusat:**
   - Sediakan helper wajib di `AppTheme`:
     - `AppTheme.s(int basePx)` → mengembalikan `Math.max(1, (int) Math.round(basePx * UI_SCALE))`
     - `AppTheme.sf(float basePx)` → mengembalikan `(float) (basePx * UI_SCALE)`
     - `AppTheme.font(int style, float baseSize)` → menghasilkan font dengan ukuran `baseSize * UI_SCALE`
     - `AppTheme.insets(int top, int left, int bottom, int right)` → menghasilkan `Insets` yang sudah diskalakan
     - `AppTheme.dim(int baseW, int baseH)` → menghasilkan `Dimension` yang sudah diskalakan
4. **Terapkan ke SELURUH Aplikasi Tanpa Terkecuali:**
   - Pastikan seluruh konstanta font di `AppTheme` (judul halaman `26–28pt`, KPI `28–30pt`, subjudul `13.5–14pt`, isi tabel `14pt`, header tabel `13pt`, input/dropdown `14.5pt`, tombol `14pt`, badge status `13pt`, sidebar `14pt`, footer `13pt`) dibuat melalui `AppTheme.font(...)`.
   - Pastikan **seluruh** ukuran dimensi tetap (`sidebarWidth = s(248)`, `buttonHeight = s(42)`, `fieldHeight = s(44)`, `tableRowHeight = s(54)`, `tableHeaderHeight = s(48)`, `cardRadius = s(16)`, `padding`, `gap`, ukuran `CategoryDonutChart`, tebal `SegmentedStockBar`, dan seluruh ukuran serta ketebalan stroke di `VectorIcons`) menggunakan `AppTheme.s(...)` / `AppTheme.sf(...)`.

---

## Langkah 3: Perbaikan Proporsi Jendela Utama & Mode Full Screen (`MainFrame` & Views)

1. **Ukuran Awal Jendela yang Proporsional (Mode Non-Full Screen):**
   - Hitung area kerja layar yang tersedia lewat `GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds()`.
   - Atur ukuran default `MainFrame` menjadi sekitar `84%` lebar × `86%` tinggi area kerja layar (dengan batas minimum yang aman, misal `s(1060) x s(680)` dan tidak pernah melebihi `95%` area kerja layar).
   - Buka jendela di tengah layar (`setLocationRelativeTo(null)`).
   - Dengan ini, perpindahan dari mode windowed ke full screen tidak lagi terasa jomplang atau tiba-tiba terlihat kecil.
2. **Kenyamanan Tampilan Saat Full Screen (Layar Lebar):**
   - Pada area konten utama (`InventoryView`, `CategorySummaryView`, `CriticalStockView`), gunakan padding luar yang lega (`s(28)`–`s(32)`).
   - Untuk mencegah elemen di layar super lebar merenggang terlalu jauh secara horizontal, pertimbangkan pembatas lebar konten yang elegan (misal konten utama mengisi penuh secara responsif hingga `s(1520)` dan berada di tengah jika viewport jauh lebih lebar dari `s(1520)`, ATAU atur bobot kolom tabel & hero card agar tetap proporsional dan nyaman dipindai mata).
3. **Proporsi Kolom `JTable` yang Lebih Baik (`InventoryView` & `CriticalStockView`):**
   - Atur `preferredWidth` dan `minWidth` kolom tabel secara proporsional (menggunakan `AppTheme.s(...)`) dengan prioritas ruang terbesar pada **`Nama Barang`** (sekitar `28%–32%` dari lebar tabel) agar nama barang seperti *"Keyboard Mechanical RGB, Switch Blue"* dan *"Spidol Whiteboard Snowman Hitam"* tampil penuh tanpa terpotong `...` di mode windowed maupun full screen.
   - Berikan ruang yang pas untuk `SKU` (cukup untuk pill badge tanpa sesak), `Kategori`, `Stok`, `Harga Satuan`, `Total Nilai`, dan `Status Stok` (pill badge lega dan terpusat).

---

## Langkah 4: Perbaikan Total Dialog `Tambah Barang Baru` / `Edit Barang` (`ItemFormDialog`) & `SoftComboBox`

Perbaiki seluruh kekurangan pada dialog form dan komponen dropdown:

1. **Ukuran Dialog Lebih Besar & Lega:**
   - Perbesar dimensi basis `ItemFormDialog` menjadi minimal **`base 660 x 620 px`** (lalu diskalakan dengan `AppTheme.s(...)`, dan di-clamp agar tidak melebihi `90%` lebar/tinggi layar).
   - Gunakan `pack()` setelah mengatur `preferredSize` konten utama dan tetapkan `minimumSize` yang aman agar tidak ada komponen yang tergencet atau terpotong.
   - Perbesar jarak vertikal antar field (`s(16)`–`s(18)`), padding isi form (`s(28)`), dan ukuran font di dalam form:
     - Judul modal: `base 22pt Bold`
     - Subjudul modal: `base 13.5pt`
     - Label input (`Kode SKU *`, `Nama Barang *`, dst.): `base 14pt Bold`
     - Isi input & dropdown: `base 14.5pt`
     - Tombol `Auto SKU`, `Batal`, `+ Tambah Barang` / `Simpan Perubahan`: tinggi `s(44)`, font `base 14pt Bold`, padding horizontal lega.
2. **Perbaikan Tinggi & Visual `SoftComboBox`:**
   - Samakan tinggi persis `SoftComboBox` dengan `SoftTextField` (`height = AppTheme.s(44)` atau `s(46)`).
   - Pastikan `getPreferredSize()`, `getMinimumSize()`, dan `getMaximumSize()` pada `SoftComboBox` konsisten menghormati tinggi tersebut (termasuk saat diletakkan di `GridBagLayout` atau `BoxLayout` agar tidak pernah tergencet/gepeng lagi!).
   - Pastikan padding dalam teks terpilih, ikon panah bawah vektor, dan item di popup list (`rowHeight = s(38)`) ikut diskalakan dan terlihat sejajar rapi dengan `SoftTextField`.
3. **Perbaikan Kotak `Aturan Status Stok Otomatis` (Anti-Terpotong):**
   - Ubah struktur kotak info di bagian bawah form menjadi **2 baris yang rapi** agar tidak pernah terpotong pada lebar apa pun:
     - **Baris 1:** Label kecil `Aturan Status Stok Otomatis:` (teks muted semi-bold).
     - **Baris 2:** Tiga indikator sejajar dengan spasi lega (`• Habis (0 unit)`   `• Menipis (1–5 unit)`   `• Aman (> 5 unit)`), menggunakan warna semantik soft yang sesuai.
4. **Cek Dialog Lainnya (`SoftConfirmDialog`, Pesan Validasi, dll.):**
   - Pastikan dialog konfirmasi hapus dan pesan error/sukses juga diskalakan menggunakan `AppTheme.s(...)` (lebar basis minimal `460px` terskala) dengan tombol dan teks yang lega dan tidak terpotong.

---

## Langkah 5: Sinkronisasi Skill & Verifikasi Akhir

1. **Perbarui Skill Lokal (`.agents/skills/swing-soft-modern-ui/`):**
   - Tambahkan catatan ringkas mengenai mekanisme `AppTheme.initScale(GraphicsConfiguration)` dan aturan scaling `AppTheme.s(...)` ke `resources/design-tokens.md` dan `resources/swing-components.md` agar dokumentasi skill selalu akurat dengan implementasi terbaru.
2. **Kompilasi & Uji Menyeluruh:**
   - Compile ulang seluruh proyek (`javac -encoding UTF-8 -d bin ...`) dan pastikan **0 error**.
   - Verifikasi tidak ada `NullPointerException`, exception layout, atau regresi pada seluruh fitur backend (CRUD, Auto-SKU, CSV load/save/import/export, HashMap Ringkasan Kategori, Stok Kritis, Custom Exceptions, String Operations).
   - Uji secara khusus apakah `AppTheme.UI_SCALE` tercetak informatif (opsional di console log startup, misal `[UI] Screen: 2560x1440 | JVM scale: 1.0 | Applied UI scale: 1.45`) sehingga saya bisa memverifikasi bahwa scaling aktif dengan benar saat saya menjalankannya.

## Ringkasan Output yang Diharapkan di Akhir Sesi

Setelah selesai, tampilkan ringkasan singkat berisi:
1. Daftar file yang diperbaiki beserta perubahan inti (termasuk rumus scaling yang diterapkan).
2. Konfirmasi hasil kompilasi dan smoke test.
3. Perintah menjalankan aplikasi (termasuk contoh opsi opsional `-Dapp.uiScale=1.5` jika saya ingin mencoba skala manual di terminal).