package com.ecom.exception;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class APIError {
    private String message;
    private boolean success;
    private LocalDateTime timestamp;

    public APIError(String message, boolean success) {
        this.message = message;
        this.success = success;
        this.timestamp = LocalDateTime.now();
    }
    // Getters and Setters
}