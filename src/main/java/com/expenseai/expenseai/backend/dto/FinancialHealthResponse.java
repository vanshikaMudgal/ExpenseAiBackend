package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List; /**
 * FinancialHealthResponse DTO - overall financial health metrics
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialHealthResponse {

    private Double savingsRate; // Savings / Income percentage
    private Double expenseRatio; // Expense / Income percentage
    private Double averageMonthlyIncome;
    private Double averageMonthlyExpense;
    private String healthStatus; // EXCELLENT, GOOD, AVERAGE, POOR
    private List<String> recommendations;
}
