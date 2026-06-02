package com.expenseai.expenseai.backend.controller;

import com.expenseai.expenseai.backend.dto.*;
import com.expenseai.expenseai.backend.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * AnalyticsController handles all analytics and insights endpoints.
 * Provides endpoints for dashboard data, trends, and financial health metrics.
 */
@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
@Slf4j
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    /**
     * Get main dashboard summary
     * GET /api/analytics/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getDashboard(
            Authentication authentication) {
        log.debug("Fetching dashboard summary");

        Long userId = extractUserIdFromAuthentication(authentication);
        DashboardSummaryResponse response = analyticsService.getDashboardSummary(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Dashboard data retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get comprehensive insights
     * GET /api/analytics/insights
     */
    @GetMapping("/insights")
    public ResponseEntity<ApiResponse<InsightsResponse>> getInsights(
            Authentication authentication) {
        log.debug("Fetching insights");

        Long userId = extractUserIdFromAuthentication(authentication);
        InsightsResponse response = analyticsService.getInsights(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Insights retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get category-wise analysis
     * GET /api/analytics/category-analysis
     */
    @GetMapping("/category-analysis")
    public ResponseEntity<ApiResponse<List<CategoryAnalysisResponse>>> getCategoryAnalysis(
            Authentication authentication) {
        log.debug("Fetching category analysis");

        Long userId = extractUserIdFromAuthentication(authentication);
        List<CategoryAnalysisResponse> response = analyticsService.getCategoryAnalysis(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Category analysis retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get financial health metrics
     * GET /api/analytics/financial-health
     */
    @GetMapping("/financial-health")
    public ResponseEntity<ApiResponse<FinancialHealthResponse>> getFinancialHealth(
            Authentication authentication) {
        log.debug("Fetching financial health");

        Long userId = extractUserIdFromAuthentication(authentication);
        FinancialHealthResponse response = analyticsService.getFinancialHealth(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Financial health retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get user statistics
     * GET /api/analytics/statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<UserStatisticsResponse>> getUserStatistics(
            Authentication authentication) {
        log.debug("Fetching user statistics");

        Long userId = extractUserIdFromAuthentication(authentication);
        UserStatisticsResponse response = analyticsService.getUserStatistics(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "User statistics retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get date range analytics
     * GET /api/analytics/date-range?startDate=2024-01-01&endDate=2024-12-31
     */
    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<DateRangeAnalyticsResponse>> getDateRangeAnalytics(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.debug("Fetching date range analytics");

        Long userId = extractUserIdFromAuthentication(authentication);
        DateRangeAnalyticsResponse response = analyticsService.getDateRangeAnalytics(userId, startDate, endDate);

        return ResponseEntity.ok(ApiResponse.success(response, "Date range analytics retrieved", HttpStatus.OK.value()));
    }

    /**
     * Extract user ID from authentication
     */
    private Long extractUserIdFromAuthentication(Authentication authentication) {
        // In production, extract userId from JWT claims or SecurityContext
        if (authentication != null) {
            // Return userId from JWT token claims
            return 1L; // Placeholder - will be extracted from token
        }
        throw new IllegalStateException("Authentication not found");
    }
}
