package com.expenseai.expenseai.backend.service;

import com.expenseai.expenseai.backend.dto.*;
import com.expenseai.expenseai.backend.entity.Transaction;
import com.expenseai.expenseai.backend.entity.User;
import com.expenseai.expenseai.backend.enums.TransactionCategory;
import com.expenseai.expenseai.backend.enums.TransactionType;
import com.expenseai.expenseai.backend.exception.ResourceNotFoundException;
import com.expenseai.expenseai.backend.exception.ValidationException;
import com.expenseai.expenseai.backend.repository.TransactionRepository;
import com.expenseai.expenseai.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * TransactionService handles all transaction-related operations.
 * Manages CRUD operations, filtering, and analytics.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    /**
     * Create a new transaction
     */
    public TransactionResponse createTransaction(Long userId, CreateTransactionRequest request) {
        log.info("Creating transaction for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->  ResourceNotFoundException.userNotFound(userId));

        Transaction transaction = Transaction.builder()
                .title(request.getTitle())
                .amount(request.getAmount())
                .category(request.getCategory())
                .type(request.getType())
                .note(request.getNote())
                .transactionDate(request.getTransactionDate())
                .user(user)
                .updatedAt(LocalDateTime.now())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction created: {}", savedTransaction.getId());

        return mapToResponse(savedTransaction);
    }

    /**
     * Update existing transaction
     */
    public TransactionResponse updateTransaction(Long userId, Long transactionId, UpdateTransactionRequest request) {
        log.info("Updating transaction: {} for user: {}", transactionId, userId);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() ->  ResourceNotFoundException.transactionNotFound(transactionId));

        // Verify ownership
        if (!transaction.getUser().getId().equals(userId)) {
            throw  ResourceNotFoundException.transactionNotFound(transactionId);
        }

        transaction.setTitle(request.getTitle());
        transaction.setAmount(request.getAmount());
        transaction.setCategory(request.getCategory());
        transaction.setType(request.getType());
        transaction.setNote(request.getNote());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setUpdatedAt(LocalDateTime.now());

        Transaction updatedTransaction = transactionRepository.save(transaction);
        log.info("Transaction updated: {}", transactionId);

        return mapToResponse(updatedTransaction);
    }

    /**
     * Delete transaction
     */
    public void deleteTransaction(Long userId, Long transactionId) {
        log.info("Deleting transaction: {} for user: {}", transactionId, userId);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() ->  ResourceNotFoundException.transactionNotFound(transactionId));

        // Verify ownership
        if (!transaction.getUser().getId().equals(userId)) {
            throw  ResourceNotFoundException.transactionNotFound(transactionId);
        }

        transactionRepository.delete(transaction);
        log.info("Transaction deleted: {}", transactionId);
    }

    /**
     * Get transaction by ID
     */
    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(Long userId, Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() ->  ResourceNotFoundException.transactionNotFound(transactionId));

        if (!transaction.getUser().getId().equals(userId)) {
            throw  ResourceNotFoundException.transactionNotFound(transactionId);
        }

        return mapToResponse(transaction);
    }

    /**
     * Get all transactions for user with pagination
     */
    @Transactional(readOnly = true)
    public PaginatedResponse<TransactionResponse> getAllTransactions(Long userId, Integer page, Integer pageSize) {
        log.debug("Fetching all transactions for user: {}", userId);

        Pageable pageable = PageRequest.of(page, pageSize);
        Page<Transaction> transactionPage = transactionRepository
                .findByUserIdOrderByTransactionDateDesc(userId, pageable);

        List<TransactionResponse> responses = transactionPage.getContent()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PaginatedResponse.<TransactionResponse>builder()
                .content(responses)
                .pageNumber(transactionPage.getNumber())
                .pageSize(transactionPage.getSize())
                .totalElements(transactionPage.getTotalElements())
                .totalPages(transactionPage.getTotalPages())
                .isFirst(transactionPage.isFirst())
                .isLast(transactionPage.isLast())
                .hasNext(transactionPage.hasNext())
                .hasPrevious(transactionPage.hasPrevious())
                .build();
    }

    /**
     * Get transactions by type (INCOME/EXPENSE)
     */
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByType(Long userId, TransactionType type) {
        log.debug("Fetching {} transactions for user: {}", type, userId);

        return transactionRepository.findByUserIdAndTypeOrderByTransactionDateDesc(userId, type)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get transactions by category
     */
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByCategory(Long userId, TransactionCategory category) {
        log.debug("Fetching {} transactions for user: {}", category, userId);

        return transactionRepository.findByUserIdAndCategoryOrderByTransactionDateDesc(userId, category)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get recent transactions for dashboard
     */
    @Transactional(readOnly = true)
    public List<RecentTransactionResponse> getRecentTransactions(Long userId, Integer limit) {
        log.debug("Fetching recent {} transactions for user: {}", limit, userId);

        return transactionRepository.findRecentTransactions(userId, limit)
                .stream()
                .map(this::mapToRecentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get transactions within date range
     */
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching transactions for user: {} from {} to {}", userId, startDate, endDate);

        return transactionRepository.findByUserIdAndTransactionDateBetweenOrderByTransactionDateDesc(userId, startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get monthly summary
     */
    @Transactional(readOnly = true)
    public List<MonthlyTrendResponse> getMonthlyTrends(Long userId) {
        log.debug("Fetching monthly trends for user: {}", userId);

        List<Object[]> results = transactionRepository.getMonthlyTrends(userId);

        return results.stream()
                .map(row -> MonthlyTrendResponse.builder()
                        .month((String) row[0])
                        .income(((Number) row[1]).doubleValue())
                        .expense(((Number) row[2]).doubleValue())
                        .balance(((Number) row[1]).doubleValue() - ((Number) row[2]).doubleValue())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Get category-wise spending overview for pie chart
     */
    @Transactional(readOnly = true)
    public SpendingOverviewResponse getSpendingOverview(Long userId) {
        log.debug("Fetching spending overview for user: {}", userId);

        String currentMonth = YearMonth.now().toString();
        List<Object[]> categorySpending = transactionRepository.getCategoryWiseSpending(userId, currentMonth);

        Double totalSpent = categorySpending.stream()
                .mapToDouble(row -> ((Number) row[1]).doubleValue())
                .sum();

        List<SpendingCategoryResponse> categories = categorySpending.stream()
                .map(row -> {
                    String categoryName = (String) row[0];
                    Double amount = ((Number) row[1]).doubleValue();
                    Double percentage = totalSpent > 0 ? (amount / totalSpent) * 100 : 0;

                    TransactionCategory category = TransactionCategory.valueOf(categoryName);

                    return SpendingCategoryResponse.builder()
                            .name(category.getDisplayName())
                            .amount(amount)
                            .percentage(percentage)
                            .color(category.getColorCode())
                            .build();
                })
                .collect(Collectors.toList());

        return SpendingOverviewResponse.builder()
                .month(currentMonth)
                .categories(categories)
                .totalSpent(totalSpent)
                .build();
    }

    /**
     * Get category-wise transaction summary
     */
    @Transactional(readOnly = true)
    public List<CategoryTransactionResponse> getCategoryWiseSummary(Long userId) {
        log.debug("Fetching category-wise summary for user: {}", userId);

        LocalDate now = LocalDate.now();
        List<CategoryTransactionResponse> summaries = new ArrayList<>();

        Double totalExpense = transactionRepository.getTotalExpenseByUserAndMonth(
                userId, YearMonth.now().toString()
        );
        if (totalExpense == null) totalExpense = 0.0;

        for (TransactionCategory category : TransactionCategory.values()) {
            Double spending = transactionRepository.getSpendingByCategory(
                    userId, category, now.getYear(), now.getMonthValue()
            );
            Long count = transactionRepository.countByCategory(
                    userId, category, now.getYear(), now.getMonthValue()
            );

            if (spending != null && spending > 0) {
                double percentage = totalExpense > 0 ? (spending / totalExpense) * 100 : 0;

                summaries.add(CategoryTransactionResponse.builder()
                        .category(category.getDisplayName())
                        .categoryColor(category.getColorCode())
                        .amount(spending)
                        .count(count.intValue())
                        .percentage(percentage)
                        .type(category.isIncome() ? "INCOME" : "EXPENSE")
                        .build());
            }
        }

        return summaries.stream()
                .filter(s -> s.getAmount() > 0)
                .sorted((a, b) -> b.getAmount().compareTo(a.getAmount()))
                .collect(Collectors.toList());
    }

    /**
     * Get total income by user
     */
    @Transactional(readOnly = true)
    public Double getTotalIncome(Long userId) {
        Double total = transactionRepository.getTotalIncomeByUser(userId);
        return total != null ? total : 0.0;
    }

    /**
     * Get total expense by user
     */
    @Transactional(readOnly = true)
    public Double getTotalExpense(Long userId) {
        Double total = transactionRepository.getTotalExpenseByUser(userId);
        return total != null ? total : 0.0;
    }

    /**
     * Get total income for a specific month
     */
    @Transactional(readOnly = true)
    public Double getMonthlyIncome(Long userId, String yearMonth) {
        Double total = transactionRepository.getTotalIncomeByUserAndMonth(userId, yearMonth);
        return total != null ? total : 0.0;
    }

    /**
     * Get total expense for a specific month
     */
    @Transactional(readOnly = true)
    public Double getMonthlyExpense(Long userId, String yearMonth) {
        Double total = transactionRepository.getTotalExpenseByUserAndMonth(userId, yearMonth);
        return total != null ? total : 0.0;
    }

    /**
     * Map Transaction entity to TransactionResponse DTO
     */
    private TransactionResponse mapToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .title(transaction.getTitle())
                .amount(transaction.getAmount())
                .category(transaction.getCategory().getDisplayName())
                .type(transaction.getType().name())
                .note(transaction.getNote())
                .transactionDate(transaction.getTransactionDate())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }

    /**
     * Map Transaction entity to RecentTransactionResponse DTO (optimized for dashboard)
     */
    private RecentTransactionResponse mapToRecentResponse(Transaction transaction) {
        return RecentTransactionResponse.builder()
                .id(transaction.getId())
                .title(transaction.getTitle())
                .amount(transaction.getAmount())
                .category(transaction.getCategory().getDisplayName())
                .type(transaction.getType().name())
                .categoryColor(transaction.getCategory().getColorCode())
                .transactionDate(transaction.getTransactionDate())
                .build();
    }
}
