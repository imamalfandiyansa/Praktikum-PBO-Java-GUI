package com.inventory.io;

import com.inventory.exception.InvalidInventoryDataException;
import com.inventory.model.InventoryItem;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Kelas utilitas File I/O untuk membaca dan menyimpan data inventaris dalam format CSV (UTF-8).
 */
public class CsvInventoryStorage {

    public static final String CSV_HEADER = "SKU,Nama Barang,Kategori,Stok,Harga Satuan";
    private static final int EXPECTED_COLUMNS = 5;

    /**
     * Memastikan direktori induk file tersedia sebelum operasi baca/tulis.
     *
     * @param filePath lokasi file CSV
     * @throws IOException jika direktori gagal dibuat
     */
    public void ensureParentDirectory(Path filePath) throws IOException {
        Path parent = filePath.toAbsolutePath().getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

    /**
     * Menyimpan daftar barang inventaris ke file CSV menggunakan BufferedWriter (try-with-resources).
     *
     * @param filePath lokasi file tujuan
     * @param items    daftar barang yang akan disimpan
     * @throws IOException jika terjadi kegagalan penulisan file
     */
    public void save(Path filePath, List<InventoryItem> items) throws IOException {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (InventoryItem item : items) {
                writer.write(formatCsvRow(item));
                writer.newLine();
            }
        }
    }

    /**
     * Memuat daftar barang inventaris dari file CSV menggunakan BufferedReader (try-with-resources).
     *
     * @param filePath lokasi file sumber
     * @return daftar barang hasil pembacaan CSV
     * @throws IOException                   jika file tidak dapat dibaca
     * @throws InvalidInventoryDataException jika format baris CSV korup atau nilai tidak valid
     */
    public List<InventoryItem> load(Path filePath) throws IOException, InvalidInventoryDataException {
        List<InventoryItem> items = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return items;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Hilangkan UTF-8 BOM jika ada pada baris pertama
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }

                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> fields = parseCsvLine(line, lineNumber);

                // Lewati baris header jika sesuai dengan header CSV
                if (lineNumber == 1 && isHeaderRow(fields)) {
                    continue;
                }

                if (fields.size() != EXPECTED_COLUMNS) {
                    throw new InvalidInventoryDataException(
                            "Format CSV tidak valid pada baris " + lineNumber
                                    + ": diharapkan " + EXPECTED_COLUMNS + " kolom, ditemukan " + fields.size() + "."
                    );
                }

                String sku = fields.get(0).trim().toUpperCase(Locale.ROOT);
                String namaBarang = fields.get(1).trim().replaceAll("\\s+", " ");
                String kategori = fields.get(2).trim().replaceAll("\\s+", " ");
                String stokText = fields.get(3).trim();
                String hargaText = fields.get(4).trim();

                if (sku.isEmpty() || namaBarang.isEmpty() || kategori.isEmpty()) {
                    throw new InvalidInventoryDataException(
                            "Data kosong ditemukan pada baris " + lineNumber + " (SKU, Nama Barang, atau Kategori)."
                    );
                }

                int stok;
                double hargaSatuan;
                try {
                    stok = Integer.parseInt(stokText);
                } catch (NumberFormatException e) {
                    throw new InvalidInventoryDataException(
                            "Nilai stok tidak valid pada baris " + lineNumber + ": '" + stokText + "'.", e
                    );
                }

                try {
                    hargaSatuan = Double.parseDouble(hargaText);
                } catch (NumberFormatException e) {
                    throw new InvalidInventoryDataException(
                            "Nilai harga satuan tidak valid pada baris " + lineNumber + ": '" + hargaText + "'.", e
                    );
                }

                if (stok < 0) {
                    throw new InvalidInventoryDataException(
                            "Stok tidak boleh negatif pada baris " + lineNumber + ": " + stok + "."
                    );
                }

                if (hargaSatuan <= 0 || Double.isNaN(hargaSatuan) || Double.isInfinite(hargaSatuan)) {
                    throw new InvalidInventoryDataException(
                            "Harga satuan harus lebih dari 0 pada baris " + lineNumber + ": " + hargaText + "."
                    );
                }

                items.add(new InventoryItem(sku, namaBarang, kategori, stok, hargaSatuan));
            }
        }

        return items;
    }

    /**
     * Mengubah satu InventoryItem menjadi satu baris CSV yang valid.
     */
    public String formatCsvRow(InventoryItem item) {
        String hargaFormatted = formatNumericPrice(item.getHargaSatuan());
        return escapeCsvField(item.getSku()) + ","
                + escapeCsvField(item.getNamaBarang()) + ","
                + escapeCsvField(item.getKategori()) + ","
                + item.getStok() + ","
                + hargaFormatted;
    }

    /**
     * Melakukan escaping field CSV apabila mengandung koma, tanda kutip ganda, atau newline.
     */
    public String escapeCsvField(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r");
        if (!needsQuotes) {
            return value;
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    /**
     * Mengurai satu baris CSV dengan dukungan tanda kutip ganda dan koma di dalam field.
     */
    public List<String> parseCsvLine(String line, int lineNumber) throws InvalidInventoryDataException {
        List<String> fields = new ArrayList<>();

        // Jalur cepat menggunakan split() jika baris tidak mengandung tanda kutip
        if (!line.contains("\"")) {
            String[] rawParts = line.split(",", -1);
            for (String part : rawParts) {
                fields.add(part);
            }
            return fields;
        }

        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    if (current.length() > 0) {
                        throw new InvalidInventoryDataException(
                                "Tanda kutip ganda tidak valid di tengah field pada baris " + lineNumber + "."
                        );
                    }
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }

        if (inQuotes) {
            throw new InvalidInventoryDataException(
                    "Tanda kutip ganda tidak ditutup pada baris " + lineNumber + "."
            );
        }

        fields.add(current.toString());
        return fields;
    }

    /**
     * Memeriksa apakah nilai field sudah terbungkus tanda kutip CSV.
     */
    public boolean isQuotedField(String value) {
        return value != null && value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2;
    }

    private boolean isHeaderRow(List<String> fields) {
        if (fields.size() != EXPECTED_COLUMNS) {
            return false;
        }
        String firstCol = fields.get(0).trim().toLowerCase(Locale.ROOT);
        String secondCol = fields.get(1).trim().toLowerCase(Locale.ROOT);
        return firstCol.equals("sku") && secondCol.contains("nama");
    }

    private String formatNumericPrice(double value) {
        if (value == Math.rint(value)) {
            return String.format(Locale.ROOT, "%.0f", value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
