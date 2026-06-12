package com.ledgr.transaction.dto;

import com.ledgr.common.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
        @NotNull Long categoryId,
        @NotNull @DecimalMin(value = "0.01", message = "Amount must be positive")
        @Digits(integer = 8, fraction = 2) BigDecimal amount,
        @NotNull TransactionType type,
        String description,
        @NotNull LocalDate date) {
}
