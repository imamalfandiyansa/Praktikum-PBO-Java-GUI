package com.inventory.model;

import java.util.Objects;

/**
 * Model data untuk merepresentasikan satu item barang dalam inventaris.
 */
public class InventoryItem {

    public static final String[] KATEGORI_OPTIONS = {
            "Elektronik",
            "ATK",
            "Makanan & Minuman",
            "Peralatan",
            "Lainnya"
    };

    public static final String STATUS_HABIS = "Habis";
    public static final String STATUS_MENIPIS = "Menipis";
    public static final String STATUS_AMAN = "Aman";

    private String sku;
    private String namaBarang;
    private String kategori;
    private int stok;
    private double hargaSatuan;

    public InventoryItem(String sku, String namaBarang, String kategori, int stok, double hargaSatuan) {
        this.sku = sku;
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        this.stok = stok;
        this.hargaSatuan = hargaSatuan;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    /**
     * Menghitung total nilai inventaris untuk barang ini.
     *
     * @return hasil perkalian stok dan harga satuan
     */
    public double getTotalNilai() {
        return stok * hargaSatuan;
    }

    /**
     * Menentukan status ketersediaan stok secara otomatis.
     *
     * @return "Habis" jika stok == 0, "Menipis" jika 1..5, "Aman" jika > 5
     */
    public String getStatusStok() {
        if (stok == 0) {
            return STATUS_HABIS;
        }
        if (stok <= 5) {
            return STATUS_MENIPIS;
        }
        return STATUS_AMAN;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InventoryItem)) {
            return false;
        }
        InventoryItem that = (InventoryItem) o;
        return Objects.equals(sku, that.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku);
    }

    @Override
    public String toString() {
        return "InventoryItem{"
                + "sku='" + sku + '\''
                + ", namaBarang='" + namaBarang + '\''
                + ", kategori='" + kategori + '\''
                + ", stok=" + stok
                + ", hargaSatuan=" + hargaSatuan
                + ", status='" + getStatusStok() + '\''
                + '}';
    }
}
