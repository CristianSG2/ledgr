package com.ledgr.category.dto;

import com.ledgr.common.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CategoryRequest(
        @NotBlank String name,
        @NotBlank String icon,
        @NotBlank String color,
        @NotNull TransactionType type) {
}
