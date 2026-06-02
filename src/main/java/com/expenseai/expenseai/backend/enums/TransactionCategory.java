package com.expenseai.expenseai.backend.enums;

public enum TransactionCategory {
    FOOD("Food", "#FFA500"),
    SHOPPING("Shopping", "#5B7BFF"),
    TRANSPORT("Transport", "#FFA500"),
    BILLS("Bills", "#EB6B9D"),
    ENTERTAINMENT("Entertainment", "#9B59B6"),
    SALARY("Salary", "#27AE60"),
    FREELANCE("Freelance", "#27AE60"),
    INVESTMENT("Investment", "#27AE60"),
    UTILITIES("Utilities", "#3498DB"),
    HEALTH("Health", "#E74C3C"),
    EDUCATION("Education", "#16A085"),
    OTHER("Other", "#95A5A6");

    private final String displayName;
    private final String colorCode;

    TransactionCategory(String displayName, String colorCode) {
        this.displayName = displayName;
        this.colorCode = colorCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColorCode() {
        return colorCode;
    }

    /**
     * Check if category is an income category
     */
    public boolean isIncome() {
        return this == SALARY || this == FREELANCE || this == INVESTMENT;
    }

    /**
     * Check if category is an expense category
     */
    public boolean isExpense() {
        return !isIncome();
    }
}
