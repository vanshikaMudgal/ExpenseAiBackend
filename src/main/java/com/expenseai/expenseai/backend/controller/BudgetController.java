package com.expenseai.expenseai.backend.controller;

import com.expenseai.expenseai.backend.dto.*;
import com.expenseai.expenseai.backend.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BudgetController handles all budget-related endpoints.
 * Provides endpoints for CRUD operations, tracking, and alerts.
 */
@RestController
@RequestMapping("/budgets")
@RequiredArgsConstructor
@Slf4j
public class BudgetController {

    private final BudgetService budgetService;

    /**
     * Create a new budget
     * POST /api/budgets
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BudgetResponse>> createBudget(
            Authentication authentication,
            @Valid @RequestBody CreateBudgetRequest request) {
        log.info("Creating budget");

        Long userId = extractUserIdFromAuthentication(authentication);
        BudgetResponse response = budgetService.createBudget(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Budget created successfully", HttpStatus.CREATED.value()));
    }

    /**
     * Update budget
     * PUT /api/budgets/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BudgetResponse>> updateBudget(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateBudgetRequest request) {
        log.info("Updating budget: {}", id);

        Long userId = extractUserIdFromAuthentication(authentication);
        BudgetResponse response = budgetService.updateBudget(userId, id, request);

        return ResponseEntity.ok(ApiResponse.success(response, "Budget updated successfully", HttpStatus.OK.value()));
    }

    /**
     * Delete budget
     * DELETE /api/budgets/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteBudget(
            Authentication authentication,
            @PathVariable Long id) {
        log.info("Deleting budget: {}", id);

        Long userId = extractUserIdFromAuthentication(authentication);
        budgetService.deleteBudget(userId, id);

        return ResponseEntity.ok(ApiResponse.success("Budget deleted successfully", HttpStatus.OK.value()));
    }

    /**
     * Get budget by ID
     * GET /api/budgets/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BudgetResponse>> getBudget(
            Authentication authentication,
            @PathVariable Long id) {
        log.debug("Fetching budget: {}", id);

        Long userId = extractUserIdFromAuthentication(authentication);
        BudgetResponse response = budgetService.getBudget(userId, id);

        return ResponseEntity.ok(ApiResponse.success(response, "Budget retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Get all budgets for current month
     * GET /api/budgets/current-month
     */
    @GetMapping("/current-month")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getBudgetsForCurrentMonth(
            Authentication authentication) {
        log.debug("Fetching budgets for current month");

        Long userId = extractUserIdFromAuthentication(authentication);
        List<BudgetResponse> response = budgetService.getBudgetsForCurrentMonth(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Budgets retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Get all budgets for user
     * GET /api/budgets
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getAllBudgets(
            Authentication authentication) {
        log.debug("Fetching all budgets");

        Long userId = extractUserIdFromAuthentication(authentication);
        List<BudgetResponse> response = budgetService.getAllBudgets(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Budgets retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Get active budgets with progress
     * GET /api/budgets/active/progress
     */
    @GetMapping("/active/progress")
    public ResponseEntity<ApiResponse<List<BudgetProgressResponse>>> getActiveBudgetsWithProgress(
            Authentication authentication) {
        log.debug("Fetching active budgets with progress");

        Long userId = extractUserIdFromAuthentication(authentication);
        List<BudgetProgressResponse> response = budgetService.getActiveBudgetsWithProgress(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Budget progress retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get budget alerts (exceeded and warnings)
     * GET /api/budgets/alerts
     */
    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<List<BudgetAlertResponse>>> getBudgetAlerts(
            Authentication authentication) {
        log.debug("Fetching budget alerts");

        Long userId = extractUserIdFromAuthentication(authentication);
        List<BudgetAlertResponse> response = budgetService.getBudgetAlerts(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Budget alerts retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get budget summary (overall stats)
     * GET /api/budgets/summary
     */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<BudgetSummaryResponse>> getBudgetSummary(
            Authentication authentication) {
        log.debug("Fetching budget summary");

        Long userId = extractUserIdFromAuthentication(authentication);
        BudgetSummaryResponse response = budgetService.getBudgetSummary(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Budget summary retrieved", HttpStatus.OK.value()));
    }

    /**
     * Update all budget spent amounts
     * PUT /api/budgets/update-spent
     */
    @PutMapping("/update-spent")
    public ResponseEntity<ApiResponse<String>> updateAllBudgetSpentAmounts(
            Authentication authentication) {
        log.info("Updating all budget spent amounts");

        Long userId = extractUserIdFromAuthentication(authentication);
        budgetService.updateAllBudgetSpentAmounts(userId);

        return ResponseEntity.ok(ApiResponse.success("Budget spent amounts updated", HttpStatus.OK.value()));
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

