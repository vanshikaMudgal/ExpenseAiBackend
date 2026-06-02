package com.expenseai.expenseai.backend.service;

import com.expenseai.expenseai.backend.dto.*;
import com.expenseai.expenseai.backend.entity.User;
import com.expenseai.expenseai.backend.exception.ResourceNotFoundException;
import com.expenseai.expenseai.backend.repository.BudgetRepository;
import com.expenseai.expenseai.backend.repository.TransactionRepository;
import com.expenseai.expenseai.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AnalyticsService provides financial analytics and insights.
 * Generates dashboard data, trends, and financial health metrics.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AnalyticsService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final TransactionService transactionService;
    private final BudgetService budgetService;

    /**
     * Get main dashboard summary
     */
    public DashboardSummaryResponse getDashboardSummary(Long userId) {
        log.debug("Generating dashboard summary for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.userNotFound(userId));

        String currentMonth = YearMonth.now().toString();
        String previousMonth = YearMonth.now().minusMonths(1).toString();

        // Get current month finances
        Double currentIncome = transactionService.getMonthlyIncome(userId, currentMonth);
        Double currentExpense = transactionService.getMonthlyExpense(userId, currentMonth);

        // Get previous month finances
        Double previousIncome = transactionService.getMonthlyIncome(userId, previousMonth);
        Double previousExpense = transactionService.getMonthlyExpense(userId, previousMonth);

        // Calculate percentage changes
        Double incomeChange = calculatePercentageChange(previousIncome, currentIncome);
        Double expenseChange = calculatePercentageChange(previousExpense, currentExpense);

        Double totalBalance = user.getCurrentBalance();

        // Get recent transactions
        List<RecentTransactionResponse> recentTransactions =
                transactionService.getRecentTransactions(userId, 5);

        // Get spending overview
        SpendingOverviewResponse spendingOverview =
                transactionService.getSpendingOverview(userId);

        // Get user statistics
        UserStatisticsResponse statistics = getUserStatistics(userId);

        return DashboardSummaryResponse.builder()
                .totalBalance(totalBalance)
                .totalIncome(currentIncome)
                .totalExpenses(currentExpense)
                .incomeChangePercent(incomeChange)
                .expenseChangePercent(expenseChange)
                .spendingOverview(spendingOverview)
                .recentTransactions(recentTransactions)
                .userStatistics(statistics)
                .build();
    }

    /**
     * Get comprehensive insights and analytics
     */
    public InsightsResponse getInsights(Long userId) {
        log.debug("Generating insights for user: {}", userId);

        List<MonthlyTrendResponse> monthlyTrends = transactionService.getMonthlyTrends(userId);
        List<CategoryAnalysisResponse> categoryAnalysis = getCategoryAnalysis(userId);
        List<BudgetAlertResponse> budgetAlerts = budgetService.getBudgetAlerts(userId);
        FinancialHealthResponse financialHealth = getFinancialHealth(userId);

        // Calculate average monthly spend
        Double averageSpend = monthlyTrends.stream()
                .mapToDouble(MonthlyTrendResponse::getExpense)
                .average()
                .orElse(0.0);

        // Calculate spending change
        Double spendingChange = 0.0;
        if (monthlyTrends.size() >= 2) {
            MonthlyTrendResponse latest = monthlyTrends.get(0);
            MonthlyTrendResponse previous = monthlyTrends.get(1);
            spendingChange = calculatePercentageChange(previous.getExpense(), latest.getExpense());
        }

        // AI Recommendations
        List<String> recommendations = generateRecommendations(userId, categoryAnalysis, budgetAlerts);

        return InsightsResponse.builder()
                .categoryAnalysis(categoryAnalysis)
                .monthlyTrends(monthlyTrends)
                .averageMonthlySpend(averageSpend)
                .spendingChangePercent(spendingChange)
                .budgetAlerts(budgetAlerts)
                .aiRecommendations(recommendations)
                .financialHealth(financialHealth)
                .build();
    }

    /**
     * Get category-wise analysis
     */
    public List<CategoryAnalysisResponse> getCategoryAnalysis(Long userId) {
        log.debug("Generating category analysis for user: {}", userId);

        String currentMonth = YearMonth.now().toString();
        String previousMonth = YearMonth.now().minusMonths(1).toString();
        String twoMonthsAgo = YearMonth.now().minusMonths(2).toString();

        List<CategoryAnalysisResponse> analysis = new ArrayList<>();

        List<CategoryTransactionResponse> currentCategories =
                transactionService.getCategoryWiseSummary(userId);

        for (CategoryTransactionResponse category : currentCategories) {
            // This would require additional queries - simplified for now
            Double previousAmount = transactionRepository.getTotalExpenseByUserAndMonth(userId, previousMonth);
            Double averageAmount = (transactionRepository.getTotalExpenseByUserAndMonth(userId, currentMonth) +
                    (previousAmount != null ? previousAmount : 0)) / 2;

            String trend = "STABLE";
            if (previousAmount != null) {
                Double change = calculatePercentageChange(previousAmount, category.getAmount());
                if (change > 5) trend = "UP";
                else if (change < -5) trend = "DOWN";
            }

            analysis.add(CategoryAnalysisResponse.builder()
                    .category(category.getCategory())
                    .categoryColor(category.getCategoryColor())
                    .thisMonth(category.getAmount())
                    .lastMonth(previousAmount != null ? previousAmount : 0)
                    .average(averageAmount)
                    .percentageChange(previousAmount != null ?
                            calculatePercentageChange(previousAmount, category.getAmount()) : 0)
                    .trend(trend)
                    .build());
        }

        return analysis;
    }

    /**
     * Get financial health metrics
     */
    public FinancialHealthResponse getFinancialHealth(Long userId) {
        log.debug("Calculating financial health for user: {}", userId);

        Double totalIncome = transactionService.getTotalIncome(userId);
        Double totalExpense = transactionService.getTotalExpense(userId);

        Double savingsRate = totalIncome > 0 ? ((totalIncome - totalExpense) / totalIncome) * 100 : 0;
        Double expenseRatio = totalIncome > 0 ? (totalExpense / totalIncome) * 100 : 100;

        // Calculate averages
        List<MonthlyTrendResponse> trends = transactionService.getMonthlyTrends(userId);
        Double avgMonthlyIncome = trends.stream()
                .mapToDouble(MonthlyTrendResponse::getIncome)
                .average()
                .orElse(0.0);
        Double avgMonthlyExpense = trends.stream()
                .mapToDouble(MonthlyTrendResponse::getExpense)
                .average()
                .orElse(0.0);

        // Determine health status
        String healthStatus = "GOOD";
        if (savingsRate > 30) healthStatus = "EXCELLENT";
        else if (savingsRate > 10) healthStatus = "GOOD";
        else if (savingsRate > 0) healthStatus = "AVERAGE";
        else healthStatus = "POOR";

        // Generate recommendations
        List<String> recommendations = new ArrayList<>();
        if (expenseRatio > 80) {
            recommendations.add("Your expenses are very high relative to income. Consider reducing spending.");
        }
        if (savingsRate < 10) {
            recommendations.add("Try to save at least 10% of your monthly income.");
        }

        return FinancialHealthResponse.builder()
                .savingsRate(savingsRate)
                .expenseRatio(expenseRatio)
                .averageMonthlyIncome(avgMonthlyIncome)
                .averageMonthlyExpense(avgMonthlyExpense)
                .healthStatus(healthStatus)
                .recommendations(recommendations)
                .build();
    }

    /**
     * Get user statistics
     */
    public UserStatisticsResponse getUserStatistics(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.userNotFound(userId));

        Long totalTransactions = transactionRepository.countByUserId(userId);
        Double totalIncome = transactionService.getTotalIncome(userId);
        Double totalExpense = transactionService.getTotalExpense(userId);
        Double currentBalance = user.getCurrentBalance();

        // Calculate average monthly expense
        List<MonthlyTrendResponse> trends = transactionService.getMonthlyTrends(userId);
        Double avgMonthlyExpense = trends.stream()
                .mapToDouble(MonthlyTrendResponse::getExpense)
                .average()
                .orElse(0.0);

        // Calculate months as member
        Integer memberMonths = 0;
        if (user.getCreatedAt() != null) {
            memberMonths = (int) java.time.temporal.ChronoUnit.MONTHS
                    .between(user.getCreatedAt().toLocalDate(), LocalDate.now());
            if (memberMonths < 1) memberMonths = 1;
        }

        return UserStatisticsResponse.builder()
                .totalTransactions(totalTransactions)
                .totalSaved(currentBalance)
                .memberSinceMonths(memberMonths)
                .currentBalance(currentBalance)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .averageMonthlyExpense(avgMonthlyExpense)
                .build();
    }

    /**
     * Generate AI recommendations
     */
    private List<String> generateRecommendations(Long userId,
                                                 List<CategoryAnalysisResponse> categoryAnalysis,
                                                 List<BudgetAlertResponse> budgetAlerts) {
        List<String> recommendations = new ArrayList<>();

        // Budget alerts recommendation
        if (!budgetAlerts.isEmpty()) {
            long exceededCount = budgetAlerts.stream()
                    .filter(alert -> "EXCEEDED".equals(alert.getAlertType()))
                    .count();

            if (exceededCount > 0) {
                recommendations.add("You have exceeded " + exceededCount + " budget(s). Review your spending.");
            }
        }

        // Highest spending category
        if (!categoryAnalysis.isEmpty()) {
            CategoryAnalysisResponse highest = categoryAnalysis.stream()
                    .max(Comparator.comparing(CategoryAnalysisResponse::getThisMonth))
                    .orElse(null);

            if (highest != null && highest.getPercentageChange() > 20) {
                recommendations.add("Your " + highest.getCategory() + " spending increased by " +
                        String.format("%.1f", highest.getPercentageChange()) + "%. Consider reducing it.");
            }
        }

        // Savings recommendation
        UserStatisticsResponse stats = getUserStatistics(userId);
        if (stats.getTotalSaved() > 0) {
            recommendations.add("Great! You've saved ₹" + String.format("%.0f", stats.getTotalSaved()) +
                    " so far. Keep it up!");
        } else {
            recommendations.add("Try to create a savings goal and track it regularly.");
        }

        return recommendations;
    }

    /**
     * Calculate percentage change
     */
    private Double calculatePercentageChange(Double previous, Double current) {
        if (previous == null || previous == 0) {
            return current > 0 ? 100.0 : 0.0;
        }
        return ((current - previous) / previous) * 100;
    }

    /**
     * Get date range analytics
     */
    public DateRangeAnalyticsResponse getDateRangeAnalytics(Long userId, LocalDate startDate, LocalDate endDate) {
        log.debug("Generating analytics for date range: {} to {}", startDate, endDate);

        List<TransactionResponse> transactions = transactionService.getTransactionsByDateRange(userId, startDate, endDate);

        Double totalIncome = transactions.stream()
                .filter(t -> "INCOME".equals(t.getType()))
                .mapToDouble(TransactionResponse::getAmount)
                .sum();

        Double totalExpense = transactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .mapToDouble(TransactionResponse::getAmount)
                .sum();

        // This would need more complex grouping - simplified for now
        List<CategoryTransactionResponse> categoryBreakdown =
                transactionService.getCategoryWiseSummary(userId);

        List<MonthlyTrendResponse> monthlyBreakdown =
                transactionService.getMonthlyTrends(userId);

        return DateRangeAnalyticsResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(totalIncome - totalExpense)
                .transactionCount(transactions.size())
                .categoryBreakdown(categoryBreakdown)
                .monthlyBreakdown(monthlyBreakdown)
                .build();
    }
}
