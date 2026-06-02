package com.expenseai.expenseai.backend.controller;

import com.expenseai.expenseai.backend.dto.*;
import com.expenseai.expenseai.backend.enums.TransactionCategory;
import com.expenseai.expenseai.backend.enums.TransactionType;
import com.expenseai.expenseai.backend.service.TransactionService;
import jakarta.validation.Valid;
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
 * TransactionController handles all transaction-related endpoints.
 * Provides endpoints for CRUD operations, filtering, and analytics.
 */
@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Create a new transaction
     * POST /api/transactions
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(
            Authentication authentication,
            @Valid @RequestBody CreateTransactionRequest request) {
        log.info("Creating transaction");

        Long userId = extractUserIdFromAuthentication(authentication);
        TransactionResponse response = transactionService.createTransaction(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Transaction created successfully", HttpStatus.CREATED.value()));
    }

    /**
     * Update transaction
     * PUT /api/transactions/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> updateTransaction(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateTransactionRequest request) {
        log.info("Updating transaction: {}", id);

        Long userId = extractUserIdFromAuthentication(authentication);
        TransactionResponse response = transactionService.updateTransaction(userId, id, request);

        return ResponseEntity.ok(ApiResponse.success(response, "Transaction updated successfully", HttpStatus.OK.value()));
    }

    /**
     * Delete transaction
     * DELETE /api/transactions/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteTransaction(
            Authentication authentication,
            @PathVariable Long id) {
        log.info("Deleting transaction: {}", id);

        Long userId = extractUserIdFromAuthentication(authentication);
        transactionService.deleteTransaction(userId, id);

        return ResponseEntity.ok(ApiResponse.success("Transaction deleted successfully", HttpStatus.OK.value()));
    }

    /**
     * Get transaction by ID
     * GET /api/transactions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransaction(
            Authentication authentication,
            @PathVariable Long id) {
        log.debug("Fetching transaction: {}", id);

        Long userId = extractUserIdFromAuthentication(authentication);
        TransactionResponse response = transactionService.getTransaction(userId, id);

        return ResponseEntity.ok(ApiResponse.success(response, "Transaction retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Get all transactions with pagination
     * GET /api/transactions?page=0&pageSize=20
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PaginatedResponse<TransactionResponse>>> getAllTransactions(
            Authentication authentication,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        log.debug("Fetching all transactions");

        Long userId = extractUserIdFromAuthentication(authentication);
        PaginatedResponse<TransactionResponse> response =
                transactionService.getAllTransactions(userId, page, pageSize);

        return ResponseEntity.ok(ApiResponse.success(response, "Transactions retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Get transactions by type
     * GET /api/transactions/filter/type?type=INCOME
     */
    @GetMapping("/filter/type")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionsByType(
            Authentication authentication,
            @RequestParam TransactionType type) {
        log.debug("Fetching transactions by type: {}", type);

        Long userId = extractUserIdFromAuthentication(authentication);
        List<TransactionResponse> response = transactionService.getTransactionsByType(userId, type);

        return ResponseEntity.ok(ApiResponse.success(response, "Transactions retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Get transactions by category
     * GET /api/transactions/filter/category?category=FOOD
     */
    @GetMapping("/filter/category")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionsByCategory(
            Authentication authentication,
            @RequestParam TransactionCategory category) {
        log.debug("Fetching transactions by category: {}", category);

        Long userId = extractUserIdFromAuthentication(authentication);
        List<TransactionResponse> response = transactionService.getTransactionsByCategory(userId, category);

        return ResponseEntity.ok(ApiResponse.success(response, "Transactions retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Get recent transactions for dashboard
     * GET /api/transactions/recent?limit=5
     */
    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<RecentTransactionResponse>>> getRecentTransactions(
            Authentication authentication,
            @RequestParam(defaultValue = "5") Integer limit) {
        log.debug("Fetching recent transactions");

        Long userId = extractUserIdFromAuthentication(authentication);
        List<RecentTransactionResponse> response = transactionService.getRecentTransactions(userId, limit);

        return ResponseEntity.ok(ApiResponse.success(response, "Recent transactions retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get transactions by date range
     * GET /api/transactions/date-range?startDate=2024-01-01&endDate=2024-12-31
     */
    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionsByDateRange(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.debug("Fetching transactions between {} and {}", startDate, endDate);

        Long userId = extractUserIdFromAuthentication(authentication);
        List<TransactionResponse> response = transactionService.getTransactionsByDateRange(userId, startDate, endDate);

        return ResponseEntity.ok(ApiResponse.success(response, "Transactions retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Get category-wise summary
     * GET /api/transactions/summary/category
     */
    @GetMapping("/summary/category")
    public ResponseEntity<ApiResponse<List<CategoryTransactionResponse>>> getCategoryWiseSummary(
            Authentication authentication) {
        log.debug("Fetching category-wise summary");

        Long userId = extractUserIdFromAuthentication(authentication);
        List<CategoryTransactionResponse> response = transactionService.getCategoryWiseSummary(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Category summary retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get monthly trends
     * GET /api/transactions/trends/monthly
     */
    @GetMapping("/trends/monthly")
    public ResponseEntity<ApiResponse<List<MonthlyTrendResponse>>> getMonthlyTrends(
            Authentication authentication) {
        log.debug("Fetching monthly trends");

        Long userId = extractUserIdFromAuthentication(authentication);
        List<MonthlyTrendResponse> response = transactionService.getMonthlyTrends(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Monthly trends retrieved", HttpStatus.OK.value()));
    }

    /**
     * Get spending overview (for pie chart)
     * GET /api/transactions/overview/spending
     */
    @GetMapping("/overview/spending")
    public ResponseEntity<ApiResponse<SpendingOverviewResponse>> getSpendingOverview(
            Authentication authentication) {
        log.debug("Fetching spending overview");

        Long userId = extractUserIdFromAuthentication(authentication);
        SpendingOverviewResponse response = transactionService.getSpendingOverview(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Spending overview retrieved", HttpStatus.OK.value()));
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