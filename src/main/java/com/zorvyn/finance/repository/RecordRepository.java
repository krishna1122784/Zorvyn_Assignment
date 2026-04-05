package com.zorvyn.finance.repository;

import com.zorvyn.finance.entity.FinancialRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface RecordRepository extends JpaRepository<FinancialRecord, Long> {
    List<FinancialRecord> findByType(String type);
    List<FinancialRecord> findByCategoryIgnoreCase(String category);
    List<FinancialRecord> findByDateBetween(LocalDate startDate, LocalDate endDate);
    List<FinancialRecord> findByDateGreaterThanEqual(LocalDate startDate);
    List<FinancialRecord> findByDateLessThanEqual(LocalDate endDate);
    List<FinancialRecord> findByTypeAndCategoryIgnoreCase(String type, String category);
    List<FinancialRecord> findByTypeAndDateBetween(String type, LocalDate startDate, LocalDate endDate);
    List<FinancialRecord> findByCategoryIgnoreCaseAndDateBetween(String category, LocalDate startDate, LocalDate endDate);

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = 'INCOME'")
    BigDecimal calculateTotalIncome();

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = 'EXPENSE'")
    BigDecimal calculateTotalExpenses();

    @Query("SELECT r.category, COALESCE(SUM(r.amount), 0) FROM FinancialRecord r GROUP BY r.category")
    List<Object[]> calculateCategoryWiseTotals();

    @Query("SELECT r.category, COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = :type GROUP BY r.category")
    List<Object[]> calculateCategoryWiseTotalsByType(@Param("type") String type);

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = 'INCOME' AND r.date BETWEEN :start AND :end")
    BigDecimal calculateTotalIncomeByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = 'EXPENSE' AND r.date BETWEEN :start AND :end")
    BigDecimal calculateTotalExpensesByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
