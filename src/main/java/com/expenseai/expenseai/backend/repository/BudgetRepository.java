package com.expenseai.expenseai.backend.repository;


import com.expenseai.expenseai.backend.entity.Budget;
import com.expenseai.expenseai.backend.enums.TransactionCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * BudgetRepository handles database operations for Budget entity.
 * Provides queries for budget tracking, alerts, and analysis.
 */
@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    /**
     * Find all budgets for a user
     */
    List<Budget> findByUserId(Long userId);

    /**
     * Find budgets for current month
     */
    List<Budget> findByUserIdAndYearMonthOrderByCategoryAsc(Long userId, String yearMonth);

    /**
     * Find budget by user, category, and year-month
     */
    Optional<Budget> findByUserIdAndCategoryAndYearMonth(Long userId, TransactionCategory category, String yearMonth);

    /**
     * Find budget by user and category for specific month
     */
    Optional<Budget> findByUserIdAndCategory(Long userId, TransactionCategory category);

    /**
     * Find active budgets for a user
     */
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.isActive = true ORDER BY b.category ASC")
    List<Budget> findActiveBudgets(@Param("userId") Long userId);

    /**
     * Find exceeded budgets (spent > limit)
     */
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.spentAmount > b.limitAmount AND b.isActive = true")
    List<Budget> findExceededBudgets(@Param("userId") Long userId);

    /**
     * Find budgets in alert (80% spent or more)
     */
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId " +
            "AND (b.spentAmount / b.limitAmount) >= 0.8 AND b.spentAmount <= b.limitAmount " +
            "AND b.isActive = true")
    List<Budget> findAlertBudgets(@Param("userId") Long userId);

    /**
     * Get total budget limit for a month
     */
    @Query("SELECT SUM(b.limitAmount) FROM Budget b WHERE b.user.id = :userId AND b.yearMonth = :yearMonth AND b.isActive = true")
    Double getTotalBudgetLimit(@Param("userId") Long userId, @Param("yearMonth") String yearMonth);

    /**
     * Get total spent amount for a month
     */
    @Query("SELECT SUM(b.spentAmount) FROM Budget b WHERE b.user.id = :userId AND b.yearMonth = :yearMonth AND b.isActive = true")
    Double getTotalSpent(@Param("userId") Long userId, @Param("yearMonth") String yearMonth);

    /**
     * Count total budgets for a user
     */
    Long countByUserId(Long userId);

    /**
     * Count active budgets for a user
     */
    @Query("SELECT COUNT(b) FROM Budget b WHERE b.user.id = :userId AND b.isActive = true")
    Long countActiveBudgets(@Param("userId") Long userId);

    /**
     * Delete budgets for a specific month
     */
    void deleteByUserIdAndYearMonth(Long userId, String yearMonth);

    /**
     * Check if budget exists for category and month
     */
    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END " +
            "FROM Budget b WHERE b.user.id = :userId AND b.category = :category AND b.yearMonth = :yearMonth")
    Boolean existsBudget(@Param("userId") Long userId,
                         @Param("category") TransactionCategory category,
                         @Param("yearMonth") String yearMonth);
}
