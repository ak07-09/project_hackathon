package com.expensemanager.repository;

import com.expensemanager.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Query("SELECT e FROM Expense e LEFT JOIN FETCH e.splits s LEFT JOIN FETCH s.member " +
           "WHERE e.group.id = :groupId ORDER BY e.expenseDate DESC, e.createdAt DESC")
    List<Expense> findByGroupIdWithSplits(@Param("groupId") Long groupId);

    @Query("SELECT e FROM Expense e LEFT JOIN FETCH e.splits s LEFT JOIN FETCH s.member " +
           "WHERE e.group.id = :groupId AND e.category = :category " +
           "ORDER BY e.expenseDate DESC")
    List<Expense> findByGroupIdAndCategory(
            @Param("groupId") Long groupId,
            @Param("category") Expense.ExpenseCategory category);

    @Query("SELECT e FROM Expense e LEFT JOIN FETCH e.splits s LEFT JOIN FETCH s.member " +
           "WHERE e.group.id = :groupId AND e.expenseDate BETWEEN :start AND :end " +
           "ORDER BY e.expenseDate DESC")
    List<Expense> findByGroupIdAndDateRange(
            @Param("groupId") Long groupId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.group.id = :groupId")
    java.math.BigDecimal sumAmountByGroupId(@Param("groupId") Long groupId);
}
