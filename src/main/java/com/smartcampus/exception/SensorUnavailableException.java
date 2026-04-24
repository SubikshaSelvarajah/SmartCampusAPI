package com.smartcampus.exception;

/**
 * Part 5.3 - Thrown when a POST reading is attempted on a Sensor
 * that is in "MAINTENANCE" or "OFFLINE" status.
 * Mapped to HTTP 403 Forbidden by SensorUnavailableExceptionMapper.
 */
public class SensorUnavailableException extends RuntimeException {
    public SensorUnavailableException(String message) {
        super(message);
    }
}
