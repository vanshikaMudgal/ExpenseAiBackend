package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List; /**
 * DashboardSummaryResponse DTO - main dashboard data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryResponse {

    private Double totalBalance;
    private Double totalIncome;
    private Double totalExpenses;
    private Double incomeChangePercent;
    private Double expenseChangePercent;
    private SpendingOverviewResponse spendingOverview;
    private List<RecentTransactionResponse> recentTransactions;
    private UserStatisticsResponse userStatistics;
}
