package com.expensemanager.config;

import com.expensemanager.dto.ExpenseDTO;
import com.expensemanager.dto.GroupDTO;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Group;
import com.expensemanager.model.Member;
import com.expensemanager.service.ExpenseService;
import com.expensemanager.service.GroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final GroupService groupService;
    private final ExpenseService expenseService;

    @Override
    public void run(String... args) {
        log.info("Seeding sample data...");

        // Create a sample group
        GroupDTO.Response group = groupService.createGroup(
                GroupDTO.CreateRequest.builder()
                        .name("Goa Trip 2024")
                        .description("Friends trip to Goa")
                        .category(Group.GroupCategory.TRIP)
                        .build());

        // Add members
        Member alice = groupService.addMember(group.getId(), "Alice", "alice@example.com");
        Member bob   = groupService.addMember(group.getId(), "Bob",   "bob@example.com");
        Member carol = groupService.addMember(group.getId(), "Carol", "carol@example.com");
        Member dave  = groupService.addMember(group.getId(), "Dave",  "dave@example.com");

        // Add sample expenses
        expenseService.createExpense(group.getId(), ExpenseDTO.CreateRequest.builder()
                .description("Hotel booking")
                .amount(new BigDecimal("12000.00"))
                .category(Expense.ExpenseCategory.ACCOMMODATION)
                .paidByMemberId(alice.getId())
                .splitType(Expense.SplitType.EQUAL)
                .memberIds(List.of(alice.getId(), bob.getId(), carol.getId(), dave.getId()))
                .expenseDate(LocalDate.now().minusDays(5))
                .build());

        expenseService.createExpense(group.getId(), ExpenseDTO.CreateRequest.builder()
                .description("Cab to airport")
                .amount(new BigDecimal("1600.00"))
                .category(Expense.ExpenseCategory.TRANSPORT)
                .paidByMemberId(bob.getId())
                .splitType(Expense.SplitType.EQUAL)
                .memberIds(List.of(alice.getId(), bob.getId(), carol.getId(), dave.getId()))
                .expenseDate(LocalDate.now().minusDays(5))
                .build());

        expenseService.createExpense(group.getId(), ExpenseDTO.CreateRequest.builder()
                .description("Beach dinner")
                .amount(new BigDecimal("3200.00"))
                .category(Expense.ExpenseCategory.FOOD)
                .paidByMemberId(carol.getId())
                .splitType(Expense.SplitType.EQUAL)
                .memberIds(List.of(alice.getId(), bob.getId(), carol.getId(), dave.getId()))
                .expenseDate(LocalDate.now().minusDays(3))
                .build());

        expenseService.createExpense(group.getId(), ExpenseDTO.CreateRequest.builder()
                .description("Water sports")
                .amount(new BigDecimal("4800.00"))
                .category(Expense.ExpenseCategory.ENTERTAINMENT)
                .paidByMemberId(dave.getId())
                .splitType(Expense.SplitType.EQUAL)
                .memberIds(List.of(alice.getId(), bob.getId(), carol.getId(), dave.getId()))
                .expenseDate(LocalDate.now().minusDays(2))
                .build());

        // Create a second group
        GroupDTO.Response homeGroup = groupService.createGroup(
                GroupDTO.CreateRequest.builder()
                        .name("Flat Expenses")
                        .description("Monthly shared apartment costs")
                        .category(Group.GroupCategory.HOME)
                        .build());

        Member sam  = groupService.addMember(homeGroup.getId(), "Sam",  "sam@example.com");
        Member puja = groupService.addMember(homeGroup.getId(), "Puja", "puja@example.com");
        Member raj  = groupService.addMember(homeGroup.getId(), "Raj",  "raj@example.com");

        expenseService.createExpense(homeGroup.getId(), ExpenseDTO.CreateRequest.builder()
                .description("March Rent")
                .amount(new BigDecimal("30000.00"))
                .category(Expense.ExpenseCategory.UTILITIES)
                .paidByMemberId(sam.getId())
                .splitType(Expense.SplitType.EQUAL)
                .memberIds(List.of(sam.getId(), puja.getId(), raj.getId()))
                .expenseDate(LocalDate.now().minusDays(10))
                .build());

        expenseService.createExpense(homeGroup.getId(), ExpenseDTO.CreateRequest.builder()
                .description("Electricity bill")
                .amount(new BigDecimal("2100.00"))
                .category(Expense.ExpenseCategory.UTILITIES)
                .paidByMemberId(puja.getId())
                .splitType(Expense.SplitType.EQUAL)
                .memberIds(List.of(sam.getId(), puja.getId(), raj.getId()))
                .expenseDate(LocalDate.now().minusDays(7))
                .build());

        log.info("Sample data seeded successfully!");
    }
}
