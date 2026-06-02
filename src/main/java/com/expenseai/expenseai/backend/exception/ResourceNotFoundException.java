package com.expenseai.expenseai.backend.exception;

/**
 * Custom exception for resource not found errors
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ResourceNotFoundException userNotFound(Long userId) {
        return new ResourceNotFoundException("User not found with id: " + userId);
    }

    public static ResourceNotFoundException userNotFoundByEmail(String email) {
        return new ResourceNotFoundException("User not found with email: " + email);
    }

    public static ResourceNotFoundException transactionNotFound(Long transactionId) {
        return new ResourceNotFoundException("Transaction not found with id: " + transactionId);
    }

    public static ResourceNotFoundException budgetNotFound(Long budgetId) {
        return new ResourceNotFoundException("Budget not found with id: " + budgetId);
    }
}
