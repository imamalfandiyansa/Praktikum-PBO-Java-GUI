package com.inventory.exception;

/**
 * Exception yang dilempar ketika kode SKU sudah digunakan oleh barang lain.
 */
public class DuplicateSkuException extends Exception {

    public DuplicateSkuException(String sku) {
        super("SKU '" + sku + "' sudah terdaftar. Gunakan kode SKU lain yang unik.");
    }

    public DuplicateSkuException(String message, Throwable cause) {
        super(message, cause);
    }
}
