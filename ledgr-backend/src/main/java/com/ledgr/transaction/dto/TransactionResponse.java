package com.ledgr.transaction.dto;

import com.ledgr.category.Category;
import com.ledgr.common.TransactionType;
import com.ledgr.transaction.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(Long id, Long categoryId, String categoryName, String categoryIcon,
                                  String categoryColor, BigDecimal amount, TransactionType type,
                                  String description, LocalDate date) {

    public static TransactionResponse from(Transaction transaction, Category category) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getCategoryId(),
                category != null ? category.getName() : null,
                category != null ? category.getIcon() : null,
                category != null ? category.getColor() : null,
                transaction.getAmount(),
                transaction.getType(),
                transaction.getDescription(),
                transaction.getDate());
    }
}
