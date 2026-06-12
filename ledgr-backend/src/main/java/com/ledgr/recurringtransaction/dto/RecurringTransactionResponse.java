package com.ledgr.recurringtransaction.dto;

import com.ledgr.category.Category;
import com.ledgr.common.TransactionType;
import com.ledgr.recurringtransaction.RecurringTransaction;

import java.math.BigDecimal;

public record RecurringTransactionResponse(Long id, Long categoryId, String categoryName, String categoryIcon,
                                           String categoryColor, BigDecimal amount, TransactionType type,
                                           String description, int dayOfMonth, boolean active) {

    public static RecurringTransactionResponse from(RecurringTransaction recurring, Category category) {
        return new RecurringTransactionResponse(
                recurring.getId(),
                recurring.getCategoryId(),
                category != null ? category.getName() : null,
                category != null ? category.getIcon() : null,
                category != null ? category.getColor() : null,
                recurring.getAmount(),
                recurring.getType(),
                recurring.getDescription(),
                recurring.getDayOfMonth(),
                recurring.isActive());
    }
}
