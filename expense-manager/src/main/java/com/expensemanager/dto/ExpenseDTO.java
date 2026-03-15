package com.expensemanager.dto;

import com.expensemanager.model.Expense;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ExpenseDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateRequest {
        @NotBlank(message = "Description is required")
        private String description;

        @NotNull @DecimalMin("0.01")
        private BigDecimal amount;

        @NotNull
        private Expense.ExpenseCategory category;

        @NotNull
        private Long paidByMemberId;

        @NotNull
        private Expense.SplitType splitType;

        private LocalDate expenseDate;

        private List<Long> memberIds;
        private List<SplitDetail> exactSplits;
        private List<SplitDetail> percentageSplits;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SplitDetail {
        private Long memberId;
        private BigDecimal value;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String description;
        private BigDecimal amount;
        private Expense.ExpenseCategory category;
        private String paidByName;
        private Long paidByMemberId;
        private Expense.SplitType splitType;
        private LocalDate expenseDate;
        private LocalDateTime createdAt;
        private List<SplitResponse> splits;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SplitResponse {
        private Long memberId;
        private String memberName;
        private BigDecimal shareAmount;
        private BigDecimal sharePercentage;
        private boolean settled;
    }
}
