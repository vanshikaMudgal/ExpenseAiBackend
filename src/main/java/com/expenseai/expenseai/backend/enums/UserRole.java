package com.expenseai.expenseai.backend.enums;

public enum UserRole {
    ROLE_USER("User"),
    ROLE_ADMIN("Administrator");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
