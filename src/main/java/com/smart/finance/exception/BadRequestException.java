package com.smart.finance.exception;

/**
 * Thrown for invalid business logic (duplicate username, invalid role, etc.).
 * Maps to HTTP 400.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
