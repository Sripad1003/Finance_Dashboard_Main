package com.smart.finance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Consistent error response format across all endpoints.
 * The frontend always knows what shape to expect for errors.
 */
@Data
@AllArgsConstructor
public class ApiError {
    private int status;
    private String message;
    private Map<String, String> errors; // field-level validation errors (nullable)
    private LocalDateTime timestamp;

    public ApiError(int status, String message) {
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}
