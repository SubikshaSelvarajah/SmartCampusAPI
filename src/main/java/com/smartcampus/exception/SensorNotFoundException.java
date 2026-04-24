package com.smartcampus.exception;

/**
 * Thrown when a sensor ID is not found — used in the sub-resource locator
 * so we get a clean 404 JSON response instead of a 500.
 */
public class SensorNotFoundException extends RuntimeException {
    public SensorNotFoundException(String message) {
        super(message);
    }
}
