package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List; /**
 * InsightsResponse DTO - AI insights and recommendations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsightsResponse {

    private List<CategoryAnalysisResponse> categoryAnalysis;
    private List<MonthlyTrendResponse> monthlyTrends;
    private Double averageMonthlySpend;
    private Double spendingChangePercent;
    private List<BudgetAlertResponse> budgetAlerts;
    private List<String> aiRecommendations;
    private FinancialHealthResponse financialHealth;
}
