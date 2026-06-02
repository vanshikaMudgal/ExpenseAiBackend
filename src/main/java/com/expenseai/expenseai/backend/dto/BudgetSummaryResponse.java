package com.expenseai.expenseai.backend.dto;

import com.expenseai.expenseai.backend.enums.TransactionCategory;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetSummaryResponse {

    private Double totalBudget;
    private Double totalSpent;
    private Double totalRemaining;
    private Integer spentPercentage;
    private Integer budgetCount;
    private Integer exceededCount;
    private Integer alertCount;
}
