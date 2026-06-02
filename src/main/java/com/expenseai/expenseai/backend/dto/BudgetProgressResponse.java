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
public class BudgetProgressResponse {

    private Long id;
    private String category;
    private String categoryColor;
    private Double limitAmount;
    private Double spentAmount;
    private Double remainingAmount;
    private Integer spentPercentage;
    private Boolean isExceeded;
    private Boolean isInAlert;
    private String warningMessage;
}
