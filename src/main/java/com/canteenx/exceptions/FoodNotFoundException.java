package com.canteenx.exceptions;

/**
 * Exception thrown when a requested food item cannot be found in the catalog.
 * Demonstrates Custom Exception in Java.
 */
public class FoodNotFoundException extends Exception {

    public FoodNotFoundException(String message) {
        super(message);
    }

    public FoodNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
