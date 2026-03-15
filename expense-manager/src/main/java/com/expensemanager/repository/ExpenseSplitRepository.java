package com.expensemanager.repository;

import com.expensemanager.model.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {

    List<ExpenseSplit> findByExpenseId(Long expenseId);

    @Query("SELECT es FROM ExpenseSplit es WHERE es.member.id = :memberId " +
           "AND es.expense.group.id = :groupId")
    List<ExpenseSplit> findByMemberIdAndGroupId(
            @Param("memberId") Long memberId,
            @Param("groupId") Long groupId);

    @Query("SELECT COALESCE(SUM(es.shareAmount), 0) FROM ExpenseSplit es " +
           "WHERE es.member.id = :memberId AND es.expense.group.id = :groupId")
    BigDecimal sumShareAmountByMemberAndGroup(
            @Param("memberId") Long memberId,
            @Param("groupId") Long groupId);
}
