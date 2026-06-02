package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor; /**
 * MonthlyTrendResponse DTO - for line/bar chart data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyTrendResponse {

    private String month;
    private Double income;
    private Double expense;
    private Double balance;
}
