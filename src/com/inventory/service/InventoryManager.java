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
