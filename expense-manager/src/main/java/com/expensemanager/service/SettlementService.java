package com.expensemanager.service;

import com.expensemanager.dto.SettlementDTO;
import com.expensemanager.model.Expense;
import com.expensemanager.model.ExpenseSplit;
import com.expensemanager.model.Member;
import com.expensemanager.repository.ExpenseRepository;
import com.expensemanager.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SettlementService {

    private final ExpenseRepository expenseRepository;
    private final MemberRepository memberRepository;
    private final GroupService groupService;

    /**
     * Calculates the settlement summary for a group.
     * Uses a debt-simplification algorithm to minimize the number of transactions.
     */
    public SettlementDTO.GroupSummary getGroupSettlement(Long groupId) {
        groupService.findGroupById(groupId);
        List<Member> members = memberRepository.findByGroupId(groupId);
        List<Expense> expenses = expenseRepository.findByGroupIdWithSplits(groupId);

        // Step 1: Compute net balance per member
        Map<Long, BigDecimal> netBalance = new HashMap<>();
        Map<Long, String> memberNames = new HashMap<>();

        for (Member m : members) {
            netBalance.put(m.getId(), BigDecimal.ZERO);
            memberNames.put(m.getId(), m.getName());
        }

        BigDecimal totalExpenses = BigDecimal.ZERO;

        for (Expense expense : expenses) {
            totalExpenses = totalExpenses.add(expense.getAmount());
            Long payerId = expense.getPaidBy().getId();
            // Payer's balance increases by the full amount
            netBalance.merge(payerId, expense.getAmount(), BigDecimal::add);

            // Each participant's balance decreases by their share
            for (ExpenseSplit split : expense.getSplits()) {
                Long memberId = split.getMember().getId();
                netBalance.merge(memberId, split.getShareAmount().negate(), BigDecimal::add);
            }
        }

        // Step 2: Build balance responses
        List<SettlementDTO.MemberBalance> balances = members.stream().map(m -> {
            BigDecimal paid = expenses.stream()
                    .filter(e -> e.getPaidBy().getId().equals(m.getId()))
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal owed = expenses.stream()
                    .flatMap(e -> e.getSplits().stream())
                    .filter(s -> s.getMember().getId().equals(m.getId()))
                    .map(ExpenseSplit::getShareAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return SettlementDTO.MemberBalance.builder()
                    .memberId(m.getId())
                    .memberName(m.getName())
                    .totalPaid(paid)
                    .totalOwed(owed)
                    .netBalance(netBalance.getOrDefault(m.getId(), BigDecimal.ZERO))
                    .build();
        }).collect(Collectors.toList());

        // Step 3: Simplify debts using greedy creditor/debtor matching
        List<SettlementDTO.Transaction> settlements = simplifyDebts(netBalance, memberNames);

        return SettlementDTO.GroupSummary.builder()
                .groupId(groupId)
                .groupName(groupService.findGroupById(groupId).getName())
                .totalExpenses(totalExpenses)
                .balances(balances)
                .settlements(settlements)
                .build();
    }

    /**
     * Greedy algorithm to minimize the number of settlement transactions.
     * Positive balance = owed money (creditor). Negative balance = owes money (debtor).
     */
    private List<SettlementDTO.Transaction> simplifyDebts(
            Map<Long, BigDecimal> netBalance, Map<Long, String> memberNames) {

        List<SettlementDTO.Transaction> transactions = new ArrayList<>();

        // Separate into creditors (positive) and debtors (negative)
        PriorityQueue<long[]> creditors = new PriorityQueue<>(
                (a, b) -> Long.compare(b[1], a[1])); // max-heap by balance (scaled)
        PriorityQueue<long[]> debtors = new PriorityQueue<>(
                (a, b) -> Long.compare(a[1], b[1]));  // min-heap by balance

        for (Map.Entry<Long, BigDecimal> entry : netBalance.entrySet()) {
            long scaledBalance = entry.getValue()
                    .setScale(2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .longValue();
            if (scaledBalance > 0) {
                creditors.offer(new long[]{entry.getKey(), scaledBalance});
            } else if (scaledBalance < 0) {
                debtors.offer(new long[]{entry.getKey(), scaledBalance});
            }
        }

        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            long[] creditor = creditors.poll();
            long[] debtor = debtors.poll();

            long amount = Math.min(creditor[1], -debtor[1]);
            BigDecimal transferAmount = BigDecimal.valueOf(amount)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            transactions.add(SettlementDTO.Transaction.builder()
                    .fromMemberId(debtor[0])
                    .fromMemberName(memberNames.get(debtor[0]))
                    .toMemberId(creditor[0])
                    .toMemberName(memberNames.get(creditor[0]))
                    .amount(transferAmount)
                    .build());

            creditor[1] -= amount;
            debtor[1] += amount;

            if (creditor[1] > 0) creditors.offer(creditor);
            if (debtor[1] < 0) debtors.offer(debtor);
        }

        return transactions;
    }
}
