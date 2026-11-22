package com.canteenx.exceptions;

/**
 * Exception thrown when an order cannot be fulfilled due to insufficient inventory.
 * Demonstrates Custom Exception in Java.
 */
public class InsufficientStockException extends Exception {

    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(String message, Throwable cause) {
        super(message, cause);
    }
}
