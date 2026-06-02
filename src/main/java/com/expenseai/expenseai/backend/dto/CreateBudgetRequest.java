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
public class CreateBudgetRequest {

    @NotNull(message = "Category is required")
    private TransactionCategory category;

    @NotNull(message = "Limit amount is required")
    @DecimalMin(value = "1", message = "Limit amount must be greater than 0")
    private Double limitAmount;

    private String yearMonth; // Optional, defaults to current month (YYYY-MM format)
}
