package com.expenseai.expenseai.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStatisticsResponse {

    private Long totalTransactions;
    private Double totalSaved;
    private Integer memberSinceMonths;
    private Double currentBalance;
    private Double totalIncome;
    private Double totalExpense;
    private Double averageMonthlyExpense;
}
