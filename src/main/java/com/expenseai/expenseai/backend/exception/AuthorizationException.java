package com.expenseai.expenseai.backend.exception;

/**
 * Custom exception for authorization errors
 */
public class AuthorizationException extends RuntimeException {

    public AuthorizationException(String message) {
        super(message);
    }

    public AuthorizationException(String message, Throwable cause) {
        super(message, cause);
    }
}
