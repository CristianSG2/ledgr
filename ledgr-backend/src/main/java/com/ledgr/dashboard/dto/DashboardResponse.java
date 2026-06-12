package com.ledgr.dashboard.dto;

import com.ledgr.transaction.dto.TransactionResponse;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal balance,
        List<CategorySpend> spendingByCategory,
        List<TransactionResponse> recentTransactions,
        List<MonthlyPoint> monthlyEvolution,
        List<BudgetAlert> budgetAlerts) {

    public record CategorySpend(Long categoryId, String categoryName, String categoryIcon, String categoryColor,
                                BigDecimal spent, BigDecimal limit, Double percentage) {
    }

    public record MonthlyPoint(int month, int year, String label, BigDecimal income, BigDecimal expenses) {
    }

    public record BudgetAlert(Long categoryId, String categoryName, BigDecimal spent, BigDecimal limit,
                              double percentage, AlertStatus status) {
    }

    public enum AlertStatus {
        WARNING,
        EXCEEDED
    }
}
