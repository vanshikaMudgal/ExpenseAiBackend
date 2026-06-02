package com.expenseai.expenseai.backend.exception;

/**
 * Custom exception for JWT errors
 */
public class JwtException extends RuntimeException {

    public JwtException(String message) {
        super(message);
    }

    public JwtException(String message, Throwable cause) {
        super(message, cause);
    }
}
