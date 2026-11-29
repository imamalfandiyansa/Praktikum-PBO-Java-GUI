# Tugas: Siapkan Build Executable JAR & Paket Rilis (GitHub Releases)

Bertindaklah sebagai Senior Java Engineer.

Aplikasi **Mini Inventory Manager** (Java Swing Pure JDK) sudah selesai dikembangkan dengan UI/UX terbaru dan dataset 32 barang Indonesia. Sekarang saya ingin mengemas aplikasi ini menjadi **Executable JAR** dan paket `.zip` siap pakai untuk diterbitkan di **GitHub Releases**.

> **Aturan Keras:**
>
> * Tetap gunakan **Java Swing Pure JDK** (0 dependensi eksternal / fat-jar library tidak diperlukan).
> * Jangan merusak desain UI/UX, fitur CRUD, atau dataset 32 barang yang sudah berjalan baik.
> * Pastikan hasil build (`dist/`, `bin/`, `*.jar`, `*.zip`) **diabaikan di `.gitignore`** agar file biner tidak ikut ter-commit ke repository Git.
> * **Jangan `git commit` / `git push` otomatis** agar saya bisa memeriksa hasil build dan mengunggah rilisnya sendiri.

## Langkah 1: Pastikan Resolusi Path `data/inventory.csv` Aman Saat Dijalankan via JAR

Salah satu kendala umum saat menjalankan `java -jar` (atau klik ganda file `.jar`) adalah *working directory* (`user.dir`) sering kali bukan folder tempat file `.jar` berada, sehingga file `data/inventory.csv` gagal ditemukan atau tersimpan di lokasi yang salah.

1. Periksa lokasi class utama (`Main`) dan class pengelola penyimpanan CSV (`CsvStorage` / repository CSV).
2. Pastikan resolusi lokasi folder `data/inventory.csv` bekerja dengan cerdas:
   * Deteksi lokasi eksekusi melalui `Main.class.getProtectionDomain().getCodeSource().getLocation().toURI()`.
   * **Jika dijalankan dari file `.jar`** (path berakhiran `.jar`): gunakan direktori induk tempat `.jar` berada sebagai basis folder `data/inventory.csv` (fallback ke `user.dir` hanya jika direktori induk tidak dapat ditulis / *permission denied*).
   * **Jika dijalankan dari mode development (`bin/` / IDE)**: tetap gunakan `data/inventory.csv` di root proyek seperti biasa agar alur development tidak berubah.
   * **Auto-bootstrap data bawaan:** Jika folder `data/` atau file `data/inventory.csv` belum ada di sebelah file `.jar` (misalnya pengguna hanya mengunduh file `.jar`-nya saja tanpa `.zip`), aplikasi harus otomatis membuat folder `data/` dan menulis `data/inventory.csv` berisi **32 data default** agar aplikasi tetap langsung menampilkan data lengkap saat pertama dibuka.

## Langkah 2: Buat Skrip Build Rilis Lintas Sistem Operasi

Buat folder `scripts/` dengan dua skrip build yang setara agar mudah dijalankan baik di Linux/macOS maupun Windows:

### 1. `scripts/build-release.sh` (Linux / macOS — pastikan executable dengan `chmod +x`)
### 2. `scripts/build-release.bat` (Windows)

Kedua skrip harus melakukan tahapan berikut secara otomatis:

1. Menentukan versi rilis default `v1.0.0` (bisa menerima argumen versi opsional, misal `./scripts/build-release.sh v1.0.0`).
2. Membersihkan folder output lama `bin/` dan `dist/`.
3. Mengompilasi seluruh file `.java` di `src/` menggunakan `-encoding UTF-8` ke folder `bin/`.
   * Cek versi JDK lokal terlebih dahulu. Jika memungkinkan tanpa error kompilasi, gunakan `--release 17` (atau samakan dengan versi JDK minimum yang dipakai proyek jika di bawah 17) agar file `.jar` kompatibel seluas mungkin di berbagai komputer pengguna.
4. Membuat **Executable JAR** di `dist/MiniInventoryManager.jar` menggunakan perintah `jar cfe` (atau `MANIFEST.MF` dengan `Main-Class` mengarah tepat ke class utama aplikasi).
5. Menyiapkan folder staging `dist/MiniInventoryManager-v1.0.0/` berisi:
   * `MiniInventoryManager.jar`
   * `data/inventory.csv` (salinan dataset 32 barang aktif dari proyek)
   * `run-windows.bat` — skrip klik-ganda untuk Windows yang mengecek keberadaan Java lalu menjalankan `start "" javaw -jar "%~dp0MiniInventoryManager.jar"` (jika Java tidak ditemukan, tampilkan pesan ramah agar pengguna memasang Java JDK/JRE terlebih dahulu).
   * `run-linux-mac.sh` (berizin eksekusi `chmod +x`) — skrip untuk Linux/macOS yang berpindah ke direktori skrip (`cd "$(dirname "$0")"`) lalu menjalankan `java -jar MiniInventoryManager.jar` (dengan pesan ramah jika perintah `java` belum terpasang).
   * `CARA-MENJALANKAN.txt` — panduan singkat berbahasa Indonesia yang menjelaskan prasyarat Java dan cara menjalankan aplikasi di Windows, Linux, maupun macOS (termasuk opsi parameter opsional `-Dapp.uiScale=1.25` jika layar pengguna sangat tinggi resolusinya).
6. Mengemas seluruh isi `dist/MiniInventoryManager-v1.0.0/` menjadi arsip **`dist/MiniInventoryManager-v1.0.0.zip`** (di skrip `.sh`, gunakan `zip -r` jika tersedia, atau fallback ke `python3 -m zipfile` / `jar cMf` agar tidak gagal jika paket `zip` belum terinstal).
7. Menampilkan lokasi file final yang siap diunggah ke GitHub Releases:
   * `dist/MiniInventoryManager.jar`
   * `dist/MiniInventoryManager-v1.0.0.zip`

## Langkah 3: Periksa `.gitignore` dan Perbarui `README.md`

1. Periksa `.gitignore` dan pastikan entri berikut sudah tercantum (tambahkan jika belum ada, jangan hapus aturan yang sudah ada):
   ```gitignore
   bin/
   dist/
   *.jar
   *.zip
   prompt.md
   Penugasan.txt
   skills/
   .agents/
   ```
2. Perbarui `README.md` dengan menambahkan satu bagian singkat berjudul **"Unduh & Jalankan Cepat (GitHub Releases)"** (tanpa mengubah identitas **Imam Alfandiyansa / L0125047**, deskripsi program, atau bagian screenshot yang sudah ada), berisi:
   * Instruksi mengunduh `MiniInventoryManager-v1.0.0.zip` atau `MiniInventoryManager.jar` dari halaman **Releases** GitHub.
   * Perintah menjalankan via terminal (`java -jar MiniInventoryManager.jar`) atau skrip `run-windows.bat` / `run-linux-mac.sh`.

## Langkah 4: Jalankan Build & Verifikasi Menyeluruh

1. Jalankan skrip build sesuai sistem operasi saat ini (`./scripts/build-release.sh` atau `scripts\build-release.bat`).
2. Verifikasi bahwa kedua file rilis terbentuk di folder `dist/` dan ukurannya wajar:
   * `dist/MiniInventoryManager.jar`
   * `dist/MiniInventoryManager-v1.0.0.zip`
3. Periksa isi `META-INF/MANIFEST.MF` di dalam `dist/MiniInventoryManager.jar` untuk memastikan `Main-Class` tertulis benar.
4. Lakukan uji coba *standalone* (smoke test) di folder sementara terpisah (misal menyalin hanya `MiniInventoryManager.jar` ke folder uji sementara lalu menguji inisialisasi/pembacaan CSV tanpa merusak `data/inventory.csv` proyek, kemudian hapus folder uji sementara setelah selesai) untuk memastikan:
   * Tidak ada `ClassNotFoundException` atau error manifest.
   * File `data/inventory.csv` otomatis terbuat dan terbaca di folder sebelah `.jar` dengan 32 data barang.

## Ringkasan Output yang Diharapkan di Akhir Sesi

Tampilkan ringkasan singkat berisi:
1. Daftar file kode & skrip yang dibuat atau diperbarui.
2. Lokasi dan ukuran file rilis yang berhasil dibuat di folder `dist/`.
3. Hasil verifikasi `MANIFEST.MF` dan hasil uji coba *standalone* JAR.
4. Pengingat singkat perintah menjalankan ulang build di masa depan jika ada perubahan kode.