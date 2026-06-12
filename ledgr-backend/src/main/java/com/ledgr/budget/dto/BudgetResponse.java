package com.ledgr.budget.dto;

import java.math.BigDecimal;

public record BudgetResponse(Long id, Long categoryId, String categoryName, String categoryIcon,
                             String categoryColor, BigDecimal limitAmount, int month, int year,
                             BigDecimal currentSpend, double percentage) {
}
