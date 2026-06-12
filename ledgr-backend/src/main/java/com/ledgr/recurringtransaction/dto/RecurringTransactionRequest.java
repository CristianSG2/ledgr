package com.ledgr.recurringtransaction.dto;

import com.ledgr.common.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RecurringTransactionRequest(
        @NotNull Long categoryId,
        @NotNull @DecimalMin(value = "0.01", message = "Amount must be positive")
        @Digits(integer = 8, fraction = 2) BigDecimal amount,
        @NotNull TransactionType type,
        String description,
        @NotNull @Min(1) @Max(31) Integer dayOfMonth,
        Boolean active) {
}
