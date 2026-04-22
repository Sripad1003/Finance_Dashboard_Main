package com.smart.finance.repository;

import com.smart.finance.model.FinancialRecord;
import com.smart.finance.model.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Data access layer for FinancialRecord entity.
 *
 * Interview points:
 * - Page<T> + Pageable gives us pagination (page number, size, sorting) for free
 * - @Query uses JPQL (entity-based, not table-based) for complex queries
 * - Aggregation queries (SUM, GROUP BY) are pushed to the database — much faster than
 *   loading all records into Java and computing in memory
 * - The "new list(...)" syntax in JPQL creates projections — returns only what you need
 */
@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    // ===== Filtering Queries =====

    Page<FinancialRecord> findByType(TransactionType type, Pageable pageable);

    Page<FinancialRecord> findByCategory(String category, Pageable pageable);

    Page<FinancialRecord> findByDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    Page<FinancialRecord> findByTypeAndCategory(TransactionType type, String category, Pageable pageable);

    @Query("SELECT r FROM FinancialRecord r WHERE " +
           "(:type IS NULL OR r.type = :type) AND " +
           "(:category IS NULL OR r.category = :category) AND " +
           "(:startDate IS NULL OR r.date >= :startDate) AND " +
           "(:endDate IS NULL OR r.date <= :endDate)")
    Page<FinancialRecord> findWithFilters(
            @Param("type") TransactionType type,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);

    // ===== Aggregation Queries for Dashboard =====

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);

    @Query("SELECT r.category, SUM(r.amount) FROM FinancialRecord r " +
           "WHERE r.type = :type GROUP BY r.category ORDER BY SUM(r.amount) DESC")
    List<Object[]> sumByCategoryAndType(@Param("type") TransactionType type);

    @Query("SELECT FUNCTION('MONTH', r.date), FUNCTION('YEAR', r.date), r.type, SUM(r.amount) " +
           "FROM FinancialRecord r " +
           "GROUP BY FUNCTION('YEAR', r.date), FUNCTION('MONTH', r.date), r.type " +
           "ORDER BY FUNCTION('YEAR', r.date) DESC, FUNCTION('MONTH', r.date) DESC")
    List<Object[]> monthlyTrends();

    // Recent activity — latest records
    List<FinancialRecord> findTop10ByOrderByCreatedAtDesc();

    // Distinct categories for filter dropdowns
    @Query("SELECT DISTINCT r.category FROM FinancialRecord r ORDER BY r.category")
    List<String> findDistinctCategories();
}
