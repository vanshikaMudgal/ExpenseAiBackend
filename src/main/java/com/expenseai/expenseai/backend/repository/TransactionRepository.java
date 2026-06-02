package com.expenseai.expenseai.backend.repository;

import com.expenseai.expenseai.backend.entity.Transaction;
import com.expenseai.expenseai.backend.enums.TransactionCategory;
import com.expenseai.expenseai.backend.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * TransactionRepository handles database operations for Transaction entity.
 * Provides various queries for filtering, grouping, and analyzing transactions.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Find all transactions by user ID
     */
    List<Transaction> findByUserId(Long userId);

    /**
     * Find transactions by user ID with pagination
     */
    Page<Transaction> findByUserIdOrderByTransactionDateDesc(Long userId, Pageable pageable);

    /**
     * Find transactions by user ID and type
     */
    List<Transaction> findByUserIdAndTypeOrderByTransactionDateDesc(Long userId, TransactionType type);

    /**
     * Find transactions by user ID and category
     */
    List<Transaction> findByUserIdAndCategoryOrderByTransactionDateDesc(Long userId, TransactionCategory category);

    /**
     * Find transactions by user ID, type, and category
     */
    List<Transaction> findByUserIdAndTypeAndCategoryOrderByTransactionDateDesc(
            Long userId, TransactionType type, TransactionCategory category);

    /**
     * Find transactions within date range
     */
    List<Transaction> findByUserIdAndTransactionDateBetweenOrderByTransactionDateDesc(
            Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * Find transactions by user ID and date with pagination
     */
    Page<Transaction> findByUserIdAndTransactionDateBetweenOrderByTransactionDateDesc(
            Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * Get recent transactions for dashboard (last N transactions)
     */
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId ORDER BY t.transactionDate DESC LIMIT :limit")
    List<Transaction> findRecentTransactions(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * Get total income by user
     */
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND t.type = 'INCOME'")
    Double getTotalIncomeByUser(@Param("userId") Long userId);

    /**
     * Get total expense by user
     */
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND t.type = 'EXPENSE'")
    Double getTotalExpenseByUser(@Param("userId") Long userId);

    /**
     * Get total income by user and month (YYYY-MM format)
     */
    @Query(value = "SELECT SUM(t.amount) FROM transactions t " +
            "WHERE t.user_id = :userId AND t.type = 'INCOME' " +
            "AND DATE_FORMAT(t.transaction_date, '%Y-%m') = :yearMonth",
            nativeQuery = true)
    Double getTotalIncomeByUserAndMonth(@Param("userId") Long userId, @Param("yearMonth") String yearMonth);

    /**
     * Get total expense by user and month
     */
    @Query(value = "SELECT SUM(t.amount) FROM transactions t " +
            "WHERE t.user_id = :userId AND t.type = 'EXPENSE' " +
            "AND DATE_FORMAT(t.transaction_date, '%Y-%m') = :yearMonth",
            nativeQuery = true)
    Double getTotalExpenseByUserAndMonth(@Param("userId") Long userId, @Param("yearMonth") String yearMonth);

    /**
     * Get category-wise spending for current month
     */
    @Query(value = "SELECT t.category, SUM(t.amount) as total, COUNT(t.id) as count " +
            "FROM transactions t " +
            "WHERE t.user_id = :userId AND t.type = 'EXPENSE' " +
            "AND DATE_FORMAT(t.transaction_date, '%Y-%m') = :yearMonth " +
            "GROUP BY t.category ORDER BY total DESC",
            nativeQuery = true)
    List<Object[]> getCategoryWiseSpending(@Param("userId") Long userId, @Param("yearMonth") String yearMonth);

    /**
     * Get monthly summary for chart
     */
    @Query(value = "SELECT DATE_FORMAT(t.transaction_date, '%Y-%m') as month, " +
            "SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END) as income, " +
            "SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END) as expense " +
            "FROM transactions t " +
            "WHERE t.user_id = :userId " +
            "GROUP BY DATE_FORMAT(t.transaction_date, '%Y-%m') " +
            "ORDER BY month DESC LIMIT 12",
            nativeQuery = true)
    List<Object[]> getMonthlyTrends(@Param("userId") Long userId);

    /**
     * Get transaction count by user
     */
    Long countByUserId(Long userId);

    /**
     * Get transactions by user and category with pagination
     */
    Page<Transaction> findByUserIdAndCategoryOrderByTransactionDateDesc(
            Long userId, TransactionCategory category, Pageable pageable);

    /**
     * Get spending by category for a specific month
     */
    @Query("SELECT SUM(t.amount) FROM Transaction t " +
            "WHERE t.user.id = :userId AND t.category = :category " +
            "AND t.type = 'EXPENSE' " +
            "AND YEAR(t.transactionDate) = :year AND MONTH(t.transactionDate) = :month")
    Double getSpendingByCategory(@Param("userId") Long userId,
                                 @Param("category") TransactionCategory category,
                                 @Param("year") Integer year,
                                 @Param("month") Integer month);

    /**
     * Get transaction count by category
     */
    @Query("SELECT COUNT(t) FROM Transaction t " +
            "WHERE t.user.id = :userId AND t.category = :category " +
            "AND YEAR(t.transactionDate) = :year AND MONTH(t.transactionDate) = :month")
    Long countByCategory(@Param("userId") Long userId,
                         @Param("category") TransactionCategory category,
                         @Param("year") Integer year,
                         @Param("month") Integer month);
}
