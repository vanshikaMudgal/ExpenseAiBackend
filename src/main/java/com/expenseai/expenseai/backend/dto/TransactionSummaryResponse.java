package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor; /**
 * TransactionSummaryResponse DTO - for monthly/category summaries
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionSummaryResponse {

    private String month;
    private Double totalIncome;
    private Double totalExpense;
    private Double netBalance;
    private Integer transactionCount;
}
