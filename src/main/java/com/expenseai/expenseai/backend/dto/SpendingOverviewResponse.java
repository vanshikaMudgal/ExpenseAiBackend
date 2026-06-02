package com.expenseai.expenseai.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * SpendingOverviewResponse DTO - pie chart data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpendingOverviewResponse {

    private String month;
    private List<SpendingCategoryResponse> categories;
    private Double totalSpent;
}

