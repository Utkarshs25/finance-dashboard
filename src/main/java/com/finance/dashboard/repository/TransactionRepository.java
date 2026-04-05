package com.finance.dashboard.repository;

import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Find all non-deleted (respects soft delete)
    Page<Transaction> findByDeletedFalse(Pageable pageable);

    // Find by ID only if not deleted
    Optional<Transaction> findByIdAndDeletedFalse(Long id);

    // Filter by type
    Page<Transaction> findByTypeAndDeletedFalse(TransactionType type, Pageable pageable);

    // Filter by category (case-insensitive)
    Page<Transaction> findByCategoryIgnoreCaseAndDeletedFalse(String category, Pageable pageable);

    // Filter by date range
    Page<Transaction> findByDateBetweenAndDeletedFalse(LocalDate from, LocalDate to, Pageable pageable);

    // Filter by type AND category
    Page<Transaction> findByTypeAndCategoryIgnoreCaseAndDeletedFalse(
            TransactionType type, String category, Pageable pageable);

    // --- Aggregation queries for dashboard ---

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.type = :type AND t.deleted = false")
    BigDecimal sumByType(@Param("type") TransactionType type);

    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.deleted = false GROUP BY t.category ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumGroupedByCategory();

    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.type = :type AND t.deleted = false GROUP BY t.category ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumGroupedByCategoryAndType(@Param("type") TransactionType type);

    // Monthly trend: year-month + total
    @Query(value = "SELECT FORMATDATETIME(t.date, 'yyyy-MM') as month, t.type, SUM(t.amount) " +
                   "FROM transactions t WHERE t.deleted = false " +
                   "GROUP BY month, t.type ORDER BY month DESC",
           nativeQuery = true)
    List<Object[]> monthlyTrends();

    // Recent activity (last N records)
    List<Transaction> findTop10ByDeletedFalseOrderByCreatedAtDesc();
}
