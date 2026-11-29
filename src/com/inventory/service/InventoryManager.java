package com.inventory.service;

import com.inventory.exception.DuplicateSkuException;
import com.inventory.exception.InvalidInventoryDataException;
import com.inventory.model.InventoryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Service utama pengelola inventaris barang (CRUD, validasi, pencarian, filter, pengurutan, dan agregasi).
 */
public class InventoryManager {

    private static final Pattern SKU_PATTERN = Pattern.compile("^[A-Z0-9][A-Z0-9-]{1,19}$");

    private final List<InventoryItem> items = new ArrayList<>();

    /**
     * Objek ringkasan agregasi inventaris untuk satu kategori.
     */
    public static class CategorySummary {
        private final String kategori;
        private int jumlahJenisBarang;
        private int totalStok;
        private double totalNilai;

        public CategorySummary(String kategori) {
            this.kategori = kategori;
        }

        public void addItem(InventoryItem item) {
            this.jumlahJenisBarang++;
            this.totalStok += item.getStok();
            this.totalNilai += item.getTotalNilai();
        }

        public String getKategori() {
            return kategori;
        }

        public int getJumlahJenisBarang() {
            return jumlahJenisBarang;
        }

        public int getTotalStok() {
            return totalStok;
        }

        public double getTotalNilai() {
            return totalNilai;
        }
    }

    /**
     * Menambahkan barang baru ke dalam inventaris setelah validasi dan pengecekan duplikasi SKU.
     */
    public InventoryItem addItem(String sku, String namaBarang, String kategori, int stok, double hargaSatuan)
            throws InvalidInventoryDataException, DuplicateSkuException {
        String cleanSku = normalizeSku(sku);
        String cleanNama = normalizeText(namaBarang);
        String cleanKategori = normalizeText(kategori);

        validateFields(cleanSku, cleanNama, cleanKategori, stok, hargaSatuan);

        if (findIndexBySku(cleanSku) != -1) {
            throw new DuplicateSkuException(cleanSku);
        }

        InventoryItem newItem = new InventoryItem(cleanSku, cleanNama, cleanKategori, stok, hargaSatuan);
        items.add(newItem);
        return newItem;
    }

    /**
     * Memperbarui data barang berdasarkan SKU lama, dengan pengecekan bentrok SKU barang lain.
     */
    public InventoryItem updateItem(String originalSku, String newSku, String namaBarang,
                                    String kategori, int stok, double hargaSatuan)
            throws InvalidInventoryDataException, DuplicateSkuException {
        String cleanOriginalSku = normalizeSku(originalSku);
        int existingIndex = findIndexBySku(cleanOriginalSku);
        if (existingIndex == -1) {
            throw new InvalidInventoryDataException("Barang dengan SKU '" + cleanOriginalSku + "' tidak ditemukan.");
        }

        String cleanNewSku = normalizeSku(newSku);
        String cleanNama = normalizeText(namaBarang);
        String cleanKategori = normalizeText(kategori);

        validateFields(cleanNewSku, cleanNama, cleanKategori, stok, hargaSatuan);

        int duplicateIndex = findIndexBySku(cleanNewSku);
        if (duplicateIndex != -1 && duplicateIndex != existingIndex) {
            throw new DuplicateSkuException(cleanNewSku);
        }

        InventoryItem target = items.get(existingIndex);
        target.setSku(cleanNewSku);
        target.setNamaBarang(cleanNama);
        target.setKategori(cleanKategori);
        target.setStok(stok);
        target.setHargaSatuan(hargaSatuan);
        return target;
    }

    /**
     * Menghapus barang berdasarkan kode SKU.
     */
    public boolean deleteItem(String sku) {
        String cleanSku = normalizeSku(sku);
        int index = findIndexBySku(cleanSku);
        if (index == -1) {
            return false;
        }
        items.remove(index);
        return true;
    }

    /**
     * Mengganti seluruh isi inventaris dengan daftar barang baru secara aman (validasi penuh sebelum menimpa).
     */
    public void replaceAll(List<InventoryItem> newItems)
            throws InvalidInventoryDataException, DuplicateSkuException {
        List<InventoryItem> validated = new ArrayList<>();
        Map<String, Boolean> seenSkus = new HashMap<>();

        for (InventoryItem item : newItems) {
            String cleanSku = normalizeSku(item.getSku());
            String cleanNama = normalizeText(item.getNamaBarang());
            String cleanKategori = normalizeText(item.getKategori());

            validateFields(cleanSku, cleanNama, cleanKategori, item.getStok(), item.getHargaSatuan());

            if (seenSkus.containsKey(cleanSku)) {
                throw new DuplicateSkuException(cleanSku);
            }
            seenSkus.put(cleanSku, Boolean.TRUE);
            validated.add(new InventoryItem(cleanSku, cleanNama, cleanKategori, item.getStok(), item.getHargaSatuan()));
        }

        items.clear();
        items.addAll(validated);
    }

    public List<InventoryItem> getAllItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public InventoryItem findBySku(String sku) {
        int index = findIndexBySku(normalizeSku(sku));
        return index == -1 ? null : items.get(index);
    }

    /**
     * Mencari dan memfilter barang berdasarkan keyword (SKU/Nama), kategori, dan status stok.
     */
    public List<InventoryItem> searchAndFilter(String keyword, String kategoriFilter, String statusFilter) {
        String cleanKeyword = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        boolean filterKategori = kategoriFilter != null
                && !kategoriFilter.isEmpty()
                && !kategoriFilter.equalsIgnoreCase("Semua Kategori");
        boolean filterStatus = statusFilter != null
                && !statusFilter.isEmpty()
                && !statusFilter.equalsIgnoreCase("Semua Status");

        List<InventoryItem> result = new ArrayList<>();
        for (InventoryItem item : items) {
            boolean matchesKeyword = cleanKeyword.isEmpty()
                    || item.getSku().toLowerCase(Locale.ROOT).contains(cleanKeyword)
                    || item.getNamaBarang().toLowerCase(Locale.ROOT).contains(cleanKeyword);

            boolean matchesKategori = !filterKategori
                    || item.getKategori().equalsIgnoreCase(kategoriFilter);

            boolean matchesStatus = !filterStatus
                    || item.getStatusStok().equalsIgnoreCase(statusFilter);

            if (matchesKeyword && matchesKategori && matchesStatus) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Mengembalikan daftar item terurut menggunakan Comparator berdasarkan SKU secara ascending.
     */
    public List<InventoryItem> getItemsSortedBySku() {
        List<InventoryItem> sorted = new ArrayList<>(items);
        sorted.sort(Comparator.comparing(InventoryItem::getSku, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    /**
     * Mengembalikan daftar item terurut menggunakan Comparator berdasarkan stok (terendah ke tertinggi).
     */
    public List<InventoryItem> getItemsSortedByStok() {
        List<InventoryItem> sorted = new ArrayList<>(items);
        sorted.sort(Comparator.comparingInt(InventoryItem::getStok)
                .thenComparing(InventoryItem::getSku, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    /**
     * Menghasilkan kode SKU unik otomatis berdasarkan kategori terpilih (misal ELK-001, ATK-002).
     */
    public String generateAutoSku(String kategori) {
        String prefix = resolveCategoryPrefix(kategori);
        String prefixWithDash = prefix + "-";
        int maxNumber = 0;

        for (InventoryItem item : items) {
            String existingSku = item.getSku().toUpperCase(Locale.ROOT);
            if (existingSku.startsWith(prefixWithDash)) {
                String suffix = existingSku.substring(prefixWithDash.length());
                try {
                    int number = Integer.parseInt(suffix);
                    if (number > maxNumber) {
                        maxNumber = number;
                    }
                } catch (NumberFormatException ignored) {
                    // Abaikan SKU dengan pola suffix non-numerik
                }
            }
        }

        int nextNumber = maxNumber + 1;
        String candidate = String.format(Locale.ROOT, "%s-%03d", prefix, nextNumber);
        while (findIndexBySku(candidate) != -1) {
            nextNumber++;
            candidate = String.format(Locale.ROOT, "%s-%03d", prefix, nextNumber);
        }
        return candidate;
    }

    /**
     * Menghitung ringkasan jumlah jenis barang, total unit stok, dan total nilai per kategori menggunakan Map.
     */
    public Map<String, CategorySummary> getCategorySummaries() {
        Map<String, CategorySummary> rawMap = new HashMap<>();

        for (InventoryItem item : items) {
            String kategori = item.getKategori();
            CategorySummary summary = rawMap.computeIfAbsent(kategori, CategorySummary::new);
            summary.addItem(item);
        }

        // Susun urutan kategori standar terlebih dahulu, lalu kategori tambahan lainnya
        Map<String, CategorySummary> ordered = new LinkedHashMap<>();
        for (String defaultCategory : InventoryItem.KATEGORI_OPTIONS) {
            if (rawMap.containsKey(defaultCategory)) {
                ordered.put(defaultCategory, rawMap.get(defaultCategory));
            }
        }

        List<String> extraCategories = new ArrayList<>();
        for (String key : rawMap.keySet()) {
            if (!ordered.containsKey(key)) {
                extraCategories.add(key);
            }
        }
        extraCategories.sort(String.CASE_INSENSITIVE_ORDER);
        for (String extra : extraCategories) {
            ordered.put(extra, rawMap.get(extra));
        }

        return ordered;
    }

    public int getTotalJenisBarang() {
        return items.size();
    }

    public int getTotalUnitStok() {
        int total = 0;
        for (InventoryItem item : items) {
            total += item.getStok();
        }
        return total;
    }

    public double getTotalNilaiInventaris() {
        double total = 0.0;
        for (InventoryItem item : items) {
            total += item.getTotalNilai();
        }
        return total;
    }

    public int getJumlahMenipisAtauHabis() {
        int count = 0;
        for (InventoryItem item : items) {
            String status = item.getStatusStok();
            if (InventoryItem.STATUS_HABIS.equals(status) || InventoryItem.STATUS_MENIPIS.equals(status)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Menghitung jumlah jenis barang untuk status stok tertentu (Aman, Menipis, atau Habis).
     */
    public int countByStatus(String status) {
        if (status == null) {
            return 0;
        }
        int count = 0;
        for (InventoryItem item : items) {
            if (status.equalsIgnoreCase(item.getStatusStok())) {
                count++;
            }
        }
        return count;
    }

    /**
     * Mengembalikan daftar barang stok kritis (Habis dan Menipis), diurutkan dari stok terendah.
     */
    public List<InventoryItem> getCriticalStockItems() {
        List<InventoryItem> critical = new ArrayList<>();
        for (InventoryItem item : getItemsSortedByStok()) {
            String status = item.getStatusStok();
            if (InventoryItem.STATUS_HABIS.equals(status) || InventoryItem.STATUS_MENIPIS.equals(status)) {
                critical.add(item);
            }
        }
        return critical;
    }

    /**
     * Menghasilkan daftar 32 data barang default (seed data) realistis pasar Indonesia lintas 5 kategori.
     * Digunakan ketika file data/inventory.csv belum ada atau kosong.
     */
    public static List<InventoryItem> createDefaultSeedItems() {
        List<InventoryItem> seeds = new ArrayList<>(32);

        // Elektronik (7 item)
        seeds.add(new InventoryItem("ELK-001", "Mouse Wireless Logitech M331", "Elektronik", 18, 245000));
        seeds.add(new InventoryItem("ELK-002", "Keyboard Mechanical RGB, Switch Blue", "Elektronik", 4, 485000));
        seeds.add(new InventoryItem("ELK-003", "Monitor LED 24 Inch Full HD", "Elektronik", 0, 1650000));
        seeds.add(new InventoryItem("ELK-004", "Flashdisk Sandisk Ultra 64GB USB 3.0", "Elektronik", 25, 85000));
        seeds.add(new InventoryItem("ELK-005", "SSD NVMe M.2 512GB Gen3", "Elektronik", 3, 620000));
        seeds.add(new InventoryItem("ELK-006", "Headset Gaming Over-Ear Mikrofon", "Elektronik", 11, 275000));
        seeds.add(new InventoryItem("ELK-007", "Kabel HDMI 2.0 Braided, Panjang 2 Meter", "Elektronik", 14, 55000));

        // ATK (7 item)
        seeds.add(new InventoryItem("ATK-001", "Kertas HVS Sinar Dunia A4 80gsm (1 Rim)", "ATK", 32, 56000));
        seeds.add(new InventoryItem("ATK-002", "Spidol Whiteboard Snowman Hitam", "ATK", 3, 10500));
        seeds.add(new InventoryItem("ATK-003", "Pulpen Standard AE7 Hitam (1 Lusin)", "ATK", 20, 26000));
        seeds.add(new InventoryItem("ATK-004", "Buku Catatan Hardcover A5, 100 Lembar", "ATK", 15, 28000));
        seeds.add(new InventoryItem("ATK-005", "Stapler HD-10 Kangaro Besi", "ATK", 0, 22000));
        seeds.add(new InventoryItem("ATK-006", "Map Binder Bantex A4 Ring 25mm", "ATK", 9, 42000));
        seeds.add(new InventoryItem("ATK-007", "Tinta Printer Epson 003 Hitam Original", "ATK", 4, 92000));

        // Makanan & Minuman (6 item)
        seeds.add(new InventoryItem("MKN-001", "Kopi Arabika Gayo, Kemasan 250g", "Makanan & Minuman", 14, 68000));
        seeds.add(new InventoryItem("MKN-002", "Air Mineral Galon 19 Liter (Isi Ulang)", "Makanan & Minuman", 22, 21000));
        seeds.add(new InventoryItem("MKN-003", "Teh Celup Sariwangi Asli (Isi 50)", "Makanan & Minuman", 18, 14500));
        seeds.add(new InventoryItem("MKN-004", "Susu UHT Full Cream 1 Liter", "Makanan & Minuman", 5, 19500));
        seeds.add(new InventoryItem("MKN-005", "Biskuit Malkist Crackers Kaleng 400g", "Makanan & Minuman", 0, 32000));
        seeds.add(new InventoryItem("MKN-006", "Gula Pasir Gulaku Premium 1 kg", "Makanan & Minuman", 16, 17500));

        // Peralatan (6 item)
        seeds.add(new InventoryItem("PRL-001", "Obeng Set Presisi Tekiro 24-in-1", "Peralatan", 0, 125000));
        seeds.add(new InventoryItem("PRL-002", "Tang Kombinasi Tekiro 7 Inch", "Peralatan", 8, 65000));
        seeds.add(new InventoryItem("PRL-003", "Meteran Gulung 5 Meter Anti Slip", "Peralatan", 12, 35000));
        seeds.add(new InventoryItem("PRL-004", "Kunci L Set Hexagonal 9 Pcs", "Peralatan", 4, 78000));
        seeds.add(new InventoryItem("PRL-005", "Lakban Bening Daimaru 48mm (1 Roll)", "Peralatan", 28, 14000));
        seeds.add(new InventoryItem("PRL-006", "Solder Listrik 40W + Dudukan Besi", "Peralatan", 7, 58000));

        // Lainnya (6 item)
        seeds.add(new InventoryItem("LNY-001", "Kotak Penyimpanan Shinpo Container 30L", "Lainnya", 9, 89000));
        seeds.add(new InventoryItem("LNY-002", "Kabel Roll Stop Kontak Uticon 4 Lubang", "Lainnya", 11, 95000));
        seeds.add(new InventoryItem("LNY-003", "Tisu Wajah Paseo 250 Sheets 2-Ply", "Lainnya", 24, 16500));
        seeds.add(new InventoryItem("LNY-004", "Lampu LED Philips 12W Putih Cool Daylight", "Lainnya", 3, 38000));
        seeds.add(new InventoryItem("LNY-005", "Baterai Alkaline ABC AA (Isi 6 Pcs)", "Lainnya", 19, 24000));
        seeds.add(new InventoryItem("LNY-006", "Tempat Sampah Injak Plastik 15 Liter", "Lainnya", 0, 72000));

        return seeds;
    }

    public String normalizeSku(String sku) {
        if (sku == null) {
            return "";
        }
        return sku.trim().replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    public String normalizeText(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().replaceAll("\\s+", " ");
    }

    private void validateFields(String sku, String namaBarang, String kategori, int stok, double hargaSatuan)
            throws InvalidInventoryDataException {
        if (sku.isEmpty()) {
            throw new InvalidInventoryDataException("SKU tidak boleh kosong.");
        }
        if (!SKU_PATTERN.matcher(sku).matches()) {
            throw new InvalidInventoryDataException(
                    "Format SKU tidak valid ('" + sku + "'). Gunakan 2-20 karakter huruf/angka/tanda hubung (contoh: ELK-001)."
            );
        }
        if (namaBarang.isEmpty()) {
            throw new InvalidInventoryDataException("Nama barang tidak boleh kosong.");
        }
        if (kategori.isEmpty()) {
            throw new InvalidInventoryDataException("Kategori barang harus dipilih.");
        }
        if (stok < 0) {
            throw new InvalidInventoryDataException("Stok tidak boleh bernilai negatif (" + stok + ").");
        }
        if (hargaSatuan <= 0 || Double.isNaN(hargaSatuan) || Double.isInfinite(hargaSatuan)) {
            throw new InvalidInventoryDataException("Harga satuan harus lebih besar dari 0.");
        }
    }

    private int findIndexBySku(String cleanSku) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getSku().equalsIgnoreCase(cleanSku)) {
                return i;
            }
        }
        return -1;
    }

    private String resolveCategoryPrefix(String kategori) {
        String clean = normalizeText(kategori);
        if (clean.equalsIgnoreCase("Elektronik")) {
            return "ELK";
        }
        if (clean.equalsIgnoreCase("ATK")) {
            return "ATK";
        }
        if (clean.equalsIgnoreCase("Makanan & Minuman")) {
            return "MKN";
        }
        if (clean.equalsIgnoreCase("Peralatan")) {
            return "PRL";
        }
        if (clean.equalsIgnoreCase("Lainnya")) {
            return "LNY";
        }

        String lettersOnly = clean.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT);
        if (lettersOnly.length() >= 3) {
            return lettersOnly.substring(0, 3);
        }
        return String.format(Locale.ROOT, "%-3s", lettersOnly).replace(' ', 'X');
    }
}
