package com.expensemanager.dto;

import com.expensemanager.model.Group;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class GroupDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateRequest {
        @NotBlank(message = "Group name is required")
        private String name;
        private String description;
        @NotNull(message = "Category is required")
        private Group.GroupCategory category;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private Group.GroupCategory category;
        private LocalDateTime createdAt;
        private int memberCount;
        private int expenseCount;
        private BigDecimal totalAmount;
    }
}
