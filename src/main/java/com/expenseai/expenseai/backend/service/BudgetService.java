package com.expenseai.expenseai.backend.service;

import com.expenseai.expenseai.backend.dto.*;
import com.expenseai.expenseai.backend.entity.Budget;
import com.expenseai.expenseai.backend.entity.Transaction;
import com.expenseai.expenseai.backend.entity.User;
import com.expenseai.expenseai.backend.enums.TransactionCategory;
import com.expenseai.expenseai.backend.enums.TransactionType;
import com.expenseai.expenseai.backend.exception.ResourceNotFoundException;
import com.expenseai.expenseai.backend.exception.ValidationException;
import com.expenseai.expenseai.backend.repository.BudgetRepository;
import com.expenseai.expenseai.backend.repository.TransactionRepository;
import com.expenseai.expenseai.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * BudgetService handles all budget-related operations.
 * Manages budget creation, updates, tracking, and alert generation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    /**
     * Create a new budget
     */
    public BudgetResponse createBudget(Long userId, CreateBudgetRequest request) {
        log.info("Creating budget for user: {} category: {}", userId, request.getCategory());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.userNotFound(userId));

        String yearMonth = request.getYearMonth() != null ? request.getYearMonth() : YearMonth.now().toString();

        // Check if budget already exists for this category and month
        if (budgetRepository.existsBudget(userId, request.getCategory(), yearMonth)) {
            throw new ValidationException("Budget already exists for " + request.getCategory() + " in " + yearMonth);
        }

        Budget budget = Budget.builder()
                .category(request.getCategory())
                .limitAmount(request.getLimitAmount())
                .spentAmount(0.0)
                .yearMonth(yearMonth)
                .isActive(true)
                .user(user)
                .build();

        // Calculate spent amount from transactions
        budget.setSpentAmount(calculateSpentAmount(userId, request.getCategory(), yearMonth));

        Budget savedBudget = budgetRepository.save(budget);
        log.info("Budget created: {}", savedBudget.getId());

        return mapToResponse(savedBudget);
    }

    /**
     * Update existing budget
     */
    public BudgetResponse updateBudget(Long userId, Long budgetId, UpdateBudgetRequest request) {
        log.info("Updating budget: {} for user: {}", budgetId, userId);

        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> ResourceNotFoundException.budgetNotFound(budgetId));


        // Verify ownership
        if (!budget.getUser().getId().equals(userId)) {
            throw ResourceNotFoundException.budgetNotFound(budgetId);
        }

        budget.setLimitAmount(request.getLimitAmount());
        budget.setUpdatedAt(LocalDateTime.now());

        Budget updatedBudget = budgetRepository.save(budget);
        log.info("Budget updated: {}", budgetId);

        return mapToResponse(updatedBudget);
    }

    /**
     * Delete budget
     */
    public void deleteBudget(Long userId, Long budgetId) {
        log.info("Deleting budget: {} for user: {}", budgetId, userId);

        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> ResourceNotFoundException.userNotFound(userId));

        // Verify ownership
        if (!budget.getUser().getId().equals(userId)) {
            throw ResourceNotFoundException.budgetNotFound(budgetId);
        }

        budgetRepository.delete(budget);
        log.info("Budget deleted: {}", budgetId);
    }

    /**
     * Get budget by ID
     */
    @Transactional(readOnly = true)
    public BudgetResponse getBudget(Long userId, Long budgetId) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> ResourceNotFoundException.budgetNotFound(budgetId));

        if (!budget.getUser().getId().equals(userId)) {
            throw ResourceNotFoundException.budgetNotFound(budgetId);
        }

        // Update spent amount from current transactions
        updateBudgetSpentAmount(budget);

        return mapToResponse(budget);
    }

    /**
     * Get all budgets for user for current month
     */
    @Transactional(readOnly = true)
    public List<BudgetResponse> getBudgetsForCurrentMonth(Long userId) {
        log.debug("Fetching budgets for current month for user: {}", userId);

        String currentMonth = YearMonth.now().toString();
        List<Budget> budgets = budgetRepository.findByUserIdAndYearMonthOrderByCategoryAsc(userId, currentMonth);

        return budgets.stream()
                .peek(this::updateBudgetSpentAmount)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all budgets for user
     */
    @Transactional(readOnly = true)
    public List<BudgetResponse> getAllBudgets(Long userId) {
        log.debug("Fetching all budgets for user: {}", userId);

        List<Budget> budgets = budgetRepository.findByUserId(userId);

        return budgets.stream()
                .peek(this::updateBudgetSpentAmount)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get active budgets
     */
    @Transactional(readOnly = true)
    public List<BudgetProgressResponse> getActiveBudgetsWithProgress(Long userId) {
        log.debug("Fetching active budgets with progress for user: {}", userId);

        List<Budget> budgets = budgetRepository.findActiveBudgets(userId);

        return budgets.stream()
                .peek(this::updateBudgetSpentAmount)
                .map(this::mapToProgressResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get budget alerts (exceeded and in warning)
     */
    @Transactional(readOnly = true)
    public List<BudgetAlertResponse> getBudgetAlerts(Long userId) {
        log.debug("Fetching budget alerts for user: {}", userId);

        List<BudgetAlertResponse> alerts = new ArrayList<>();

        // Get exceeded budgets
        List<Budget> exceededBudgets = budgetRepository.findExceededBudgets(userId);
        alerts.addAll(exceededBudgets.stream()
                .map(this::mapToAlertResponse)
                .collect(Collectors.toList()));

        // Get alert budgets (80-100% spent)
        List<Budget> alertBudgets = budgetRepository.findAlertBudgets(userId);
        alerts.addAll(alertBudgets.stream()
                .map(this::mapToAlertResponse)
                .collect(Collectors.toList()));

        return alerts.stream()
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Get budget summary
     */
    @Transactional(readOnly = true)
    public BudgetSummaryResponse getBudgetSummary(Long userId) {
        log.debug("Fetching budget summary for user: {}", userId);

        String currentMonth = YearMonth.now().toString();

        Double totalBudget = budgetRepository.getTotalBudgetLimit(userId, currentMonth);
        Double totalSpent = budgetRepository.getTotalSpent(userId, currentMonth);
        Long budgetCount = budgetRepository.countActiveBudgets(userId);

        if (totalBudget == null) totalBudget = 0.0;
        if (totalSpent == null) totalSpent = 0.0;

        List<Budget> exceededBudgets = budgetRepository.findExceededBudgets(userId);
        List<Budget> alertBudgets = budgetRepository.findAlertBudgets(userId);

        Integer spentPercentage = totalBudget > 0 ? (int) ((totalSpent / totalBudget) * 100) : 0;
        Double totalRemaining = totalBudget - totalSpent;

        return BudgetSummaryResponse.builder()
                .totalBudget(totalBudget)
                .totalSpent(totalSpent)
                .totalRemaining(totalRemaining < 0 ? 0 : totalRemaining)
                .spentPercentage(spentPercentage)
                .budgetCount(budgetCount.intValue())
                .exceededCount(exceededBudgets.size())
                .alertCount(alertBudgets.size())
                .build();
    }

    /**
     * Update all budget spent amounts for current month
     */
    @Transactional
    public void updateAllBudgetSpentAmounts(Long userId) {
        log.debug("Updating all budget spent amounts for user: {}", userId);

        String currentMonth = YearMonth.now().toString();
        List<Budget> budgets = budgetRepository.findByUserIdAndYearMonthOrderByCategoryAsc(userId, currentMonth);

        budgets.forEach(budget -> {
            Double spentAmount = calculateSpentAmount(userId, budget.getCategory(), currentMonth);
            budget.setSpentAmount(spentAmount);
            budget.setUpdatedAt(LocalDateTime.now());
        });

        budgetRepository.saveAll(budgets);
    }

    /**
     * Calculate spent amount for a category and month
     */
    private Double calculateSpentAmount(Long userId, TransactionCategory category, String yearMonth) {
        // Parse yearMonth to extract year and month
        String[] parts = yearMonth.split("-");
        Integer year = Integer.parseInt(parts[0]);
        Integer month = Integer.parseInt(parts[1]);

        Double spent = transactionRepository.getSpendingByCategory(userId, category, year, month);
        return spent != null ? spent : 0.0;
    }

    /**
     * Update budget spent amount from transactions
     */
    private void updateBudgetSpentAmount(Budget budget) {
        Double spentAmount = calculateSpentAmount(
                budget.getUser().getId(),
                budget.getCategory(),
                budget.getYearMonth()
        );
        budget.setSpentAmount(spentAmount);
    }

    /**
     * Map Budget entity to BudgetResponse DTO
     */
    private BudgetResponse mapToResponse(Budget budget) {
        return BudgetResponse.builder()
                .id(budget.getId())
                .category(budget.getCategory().getDisplayName())
                .categoryColor(budget.getCategory().getColorCode())
                .limitAmount(budget.getLimitAmount())
                .spentAmount(budget.getSpentAmount())
                .remainingAmount(budget.getRemainingAmount())
                .spentPercentage(budget.getSpentPercentage())
                .isExceeded(budget.isExceeded())
                .isInAlert(budget.isInAlert())
                .yearMonth(budget.getYearMonth())
                .createdAt(budget.getCreatedAt())
                .build();
    }

    /**
     * Map Budget entity to BudgetProgressResponse DTO
     */
    private BudgetProgressResponse mapToProgressResponse(Budget budget) {
        Integer percentage = Math.min(budget.getSpentPercentage().intValue(), 100);
        String warning = null;

        if (budget.isExceeded()) {
            warning = "You have exceeded your budget by ₹" +
                    String.format("%.2f", Math.abs(budget.getRemainingAmount()));
        } else if (budget.isInAlert()) {
            warning = "You have used " + percentage + "% of your budget";
        }

        return BudgetProgressResponse.builder()
                .id(budget.getId())
                .category(budget.getCategory().getDisplayName())
                .categoryColor(budget.getCategory().getColorCode())
                .limitAmount(budget.getLimitAmount())
                .spentAmount(budget.getSpentAmount())
                .remainingAmount(budget.getRemainingAmount())
                .spentPercentage(percentage)
                .isExceeded(budget.isExceeded())
                .isInAlert(budget.isInAlert())
                .warningMessage(warning)
                .build();
    }

    /**
     * Map Budget entity to BudgetAlertResponse DTO
     */
    private BudgetAlertResponse mapToAlertResponse(Budget budget) {
        Integer percentage = Math.min(budget.getSpentPercentage().intValue(), 100);
        String alertType = budget.isExceeded() ? "EXCEEDED" : "WARNING";
        Boolean urgent = budget.isExceeded();

        String message;
        if (budget.isExceeded()) {
            message = "You have exceeded your " + budget.getCategory().getDisplayName() +
                    " budget by ₹" + String.format("%.2f", Math.abs(budget.getRemainingAmount()));
        } else {
            message = "You have used " + percentage + "% of your " +
                    budget.getCategory().getDisplayName() + " budget";
        }

        return BudgetAlertResponse.builder()
                .budgetId(budget.getId())
                .category(budget.getCategory().getDisplayName())
                .limitAmount(budget.getLimitAmount())
                .spentAmount(budget.getSpentAmount())
                .remainingAmount(budget.getRemainingAmount())
                .spentPercentage(percentage)
                .alertType(alertType)
                .message(message)
                .urgent(urgent)
                .build();
    }
}
