package com.expenseai.expenseai.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List; /**
 * DateRangeAnalyticsResponse DTO - for custom date range analysis
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DateRangeAnalyticsResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private Double totalIncome;
    private Double totalExpense;
    private Double netBalance;
    private Integer transactionCount;
    private List<CategoryTransactionResponse> categoryBreakdown;
    private List<MonthlyTrendResponse> monthlyBreakdown;
}
