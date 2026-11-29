package com.inventory.exception;

/**
 * Exception yang dilempar ketika data barang atau baris CSV tidak valid.
 */
public class InvalidInventoryDataException extends Exception {

    public InvalidInventoryDataException(String message) {
        super(message);
    }

    public InvalidInventoryDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
