package com.canteenx.exceptions;

/**
 * Exception thrown when order details, quantities, or statuses are invalid.
 * Demonstrates Custom Exception in Java.
 */
public class InvalidOrderException extends Exception {

    public InvalidOrderException(String message) {
        super(message);
    }

    public InvalidOrderException(String message, Throwable cause) {
        super(message, cause);
    }
}
