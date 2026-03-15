package com.expensemanager.service;

import com.expensemanager.dto.ExpenseDTO;
import com.expensemanager.model.*;
import com.expensemanager.repository.ExpenseRepository;
import com.expensemanager.repository.MemberRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final MemberRepository memberRepository;
    private final GroupService groupService;

    public ExpenseDTO.Response createExpense(Long groupId, ExpenseDTO.CreateRequest request) {
        Group group = groupService.findGroupById(groupId);

        Member paidBy = memberRepository.findById(request.getPaidByMemberId())
                .orElseThrow(() -> new EntityNotFoundException("Member not found: " + request.getPaidByMemberId()));

        Expense expense = Expense.builder()
                .description(request.getDescription())
                .amount(request.getAmount())
                .category(request.getCategory())
                .group(group)
                .paidBy(paidBy)
                .splitType(request.getSplitType())
                .expenseDate(request.getExpenseDate() != null ? request.getExpenseDate() : LocalDate.now())
                .splits(new ArrayList<>())
                .build();

        List<ExpenseSplit> splits = buildSplits(expense, request);
        expense.getSplits().addAll(splits);

        expense = expenseRepository.save(expense);
        return toResponse(expense);
    }

    @Transactional(readOnly = true)
    public List<ExpenseDTO.Response> getExpensesByGroup(Long groupId,
            Expense.ExpenseCategory category, LocalDate startDate, LocalDate endDate) {
        List<Expense> expenses;

        if (category != null) {
            expenses = expenseRepository.findByGroupIdAndCategory(groupId, category);
        } else if (startDate != null && endDate != null) {
            expenses = expenseRepository.findByGroupIdAndDateRange(groupId, startDate, endDate);
        } else {
            expenses = expenseRepository.findByGroupIdWithSplits(groupId);
        }

        return expenses.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExpenseDTO.Response getExpenseById(Long expenseId) {
        Expense expense = findExpenseById(expenseId);
        return toResponse(expense);
    }

    public void deleteExpense(Long expenseId) {
        Expense expense = findExpenseById(expenseId);
        expenseRepository.delete(expense);
    }

    // ── Split builder ─────────────────────────────────────────────────────────

    private List<ExpenseSplit> buildSplits(Expense expense, ExpenseDTO.CreateRequest request) {
        return switch (request.getSplitType()) {
            case EQUAL -> buildEqualSplits(expense, request);
            case EXACT -> buildExactSplits(expense, request);
            case PERCENTAGE -> buildPercentageSplits(expense, request);
        };
    }

    private List<ExpenseSplit> buildEqualSplits(Expense expense, ExpenseDTO.CreateRequest request) {
        List<Long> memberIds = request.getMemberIds();
        if (memberIds == null || memberIds.isEmpty()) {
            // Default: all group members
            memberIds = memberRepository.findByGroupId(expense.getGroup().getId())
                    .stream().map(Member::getId).collect(Collectors.toList());
        }

        int count = memberIds.size();
        BigDecimal shareAmount = expense.getAmount()
                .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);

        List<ExpenseSplit> splits = new ArrayList<>();
        for (Long memberId : memberIds) {
            Member member = memberRepository.findById(memberId)
                    .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberId));
            splits.add(ExpenseSplit.builder()
                    .expense(expense)
                    .member(member)
                    .shareAmount(shareAmount)
                    .build());
        }
        return splits;
    }

    private List<ExpenseSplit> buildExactSplits(Expense expense, ExpenseDTO.CreateRequest request) {
        if (request.getExactSplits() == null) throw new IllegalArgumentException("Exact splits required");

        List<ExpenseSplit> splits = new ArrayList<>();
        for (ExpenseDTO.SplitDetail detail : request.getExactSplits()) {
            Member member = memberRepository.findById(detail.getMemberId())
                    .orElseThrow(() -> new EntityNotFoundException("Member not found"));
            splits.add(ExpenseSplit.builder()
                    .expense(expense)
                    .member(member)
                    .shareAmount(detail.getValue())
                    .build());
        }
        return splits;
    }

    private List<ExpenseSplit> buildPercentageSplits(Expense expense, ExpenseDTO.CreateRequest request) {
        if (request.getPercentageSplits() == null) throw new IllegalArgumentException("Percentage splits required");

        List<ExpenseSplit> splits = new ArrayList<>();
        for (ExpenseDTO.SplitDetail detail : request.getPercentageSplits()) {
            Member member = memberRepository.findById(detail.getMemberId())
                    .orElseThrow(() -> new EntityNotFoundException("Member not found"));
            BigDecimal shareAmount = expense.getAmount()
                    .multiply(detail.getValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            splits.add(ExpenseSplit.builder()
                    .expense(expense)
                    .member(member)
                    .shareAmount(shareAmount)
                    .sharePercentage(detail.getValue())
                    .build());
        }
        return splits;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public Expense findExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Expense not found: " + id));
    }

    private ExpenseDTO.Response toResponse(Expense expense) {
        List<ExpenseDTO.SplitResponse> splitResponses = expense.getSplits().stream()
                .map(s -> ExpenseDTO.SplitResponse.builder()
                        .memberId(s.getMember().getId())
                        .memberName(s.getMember().getName())
                        .shareAmount(s.getShareAmount())
                        .sharePercentage(s.getSharePercentage())
                        .settled(s.isSettled())
                        .build())
                .collect(Collectors.toList());

        return ExpenseDTO.Response.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .category(expense.getCategory())
                .paidByName(expense.getPaidBy().getName())
                .paidByMemberId(expense.getPaidBy().getId())
                .splitType(expense.getSplitType())
                .expenseDate(expense.getExpenseDate())
                .createdAt(expense.getCreatedAt())
                .splits(splitResponses)
                .build();
    }
}
