package com.expensemanager.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

public class SettlementDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Transaction {
        private Long fromMemberId;
        private String fromMemberName;
        private Long toMemberId;
        private String toMemberName;
        private BigDecimal amount;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MemberBalance {
        private Long memberId;
        private String memberName;
        private BigDecimal totalPaid;
        private BigDecimal totalOwed;
        private BigDecimal netBalance;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class GroupSummary {
        private Long groupId;
        private String groupName;
        private BigDecimal totalExpenses;
        private List<MemberBalance> balances;
        private List<Transaction> settlements;
    }
}
