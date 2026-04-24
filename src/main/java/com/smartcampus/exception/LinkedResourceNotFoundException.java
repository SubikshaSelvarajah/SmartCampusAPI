package com.smartcampus.exception;

/**
 * Part 5.2 - Thrown when a client POSTs a Sensor with a roomId
 * that does not exist in the system.
 *
 * Why 422 and not 404?
 * - 404 means the URL/endpoint itself was not found.
 * - 422 means the request URL is valid and the JSON is well-formed,
 *   but a reference INSIDE the payload (roomId) points to a
 *   non-existent resource. The entity is semantically unprocessable.
 *
 * Mapped to HTTP 422 Unprocessable Entity by LinkedResourceNotFoundExceptionMapper.
 */
public class LinkedResourceNotFoundException extends RuntimeException {
    public LinkedResourceNotFoundException(String message) {
        super(message);
    }
}
