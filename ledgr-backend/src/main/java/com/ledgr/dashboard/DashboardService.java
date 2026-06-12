package com.ledgr.dashboard;

import com.ledgr.budget.Budget;
import com.ledgr.budget.BudgetRepository;
import com.ledgr.budget.BudgetService;
import com.ledgr.category.Category;
import com.ledgr.category.CategoryRepository;
import com.ledgr.common.TransactionType;
import com.ledgr.dashboard.dto.DashboardResponse;
import com.ledgr.dashboard.dto.DashboardResponse.AlertStatus;
import com.ledgr.dashboard.dto.DashboardResponse.BudgetAlert;
import com.ledgr.dashboard.dto.DashboardResponse.CategorySpend;
import com.ledgr.dashboard.dto.DashboardResponse.MonthlyPoint;
import com.ledgr.recurringtransaction.RecurringTransactionService;
import com.ledgr.transaction.Transaction;
import com.ledgr.transaction.TransactionRepository;
import com.ledgr.transaction.dto.TransactionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private static final int EVOLUTION_MONTHS = 6;
    private static final double ALERT_THRESHOLD = 80.0;

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final RecurringTransactionService recurringTransactionService;
    private final Clock clock;

    public DashboardService(TransactionRepository transactionRepository,
                            BudgetRepository budgetRepository,
                            CategoryRepository categoryRepository,
                            RecurringTransactionService recurringTransactionService,
                            Clock clock) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.recurringTransactionService = recurringTransactionService;
        this.clock = clock;
    }

    @Transactional
    public DashboardResponse getDashboard(Long userId, Integer month, Integer year) {
        recurringTransactionService.generateForCurrentMonth(userId);

        YearMonth now = YearMonth.now(clock);
        YearMonth period = YearMonth.of(year != null ? year : now.getYear(),
                month != null ? month : now.getMonthValue());

        List<Transaction> monthTransactions = transactionRepository
                .findByUserIdAndDateBetweenOrderByDateDescIdDesc(userId, period.atDay(1), period.atEndOfMonth());
        List<Budget> budgets = budgetRepository
                .findByUserIdAndMonthAndYearOrderById(userId, period.getMonthValue(), period.getYear());
        Map<Long, Category> categories = categoryRepository.findAllVisibleToUser(userId).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));

        BigDecimal totalIncome = total(monthTransactions, TransactionType.INCOME);
        BigDecimal totalExpenses = total(monthTransactions, TransactionType.EXPENSE);

        List<CategorySpend> spendingByCategory = spendingByCategory(monthTransactions, budgets, categories);

        List<TransactionResponse> recentTransactions = transactionRepository
                .findTop5ByUserIdOrderByDateDescIdDesc(userId).stream()
                .map(t -> TransactionResponse.from(t, categories.get(t.getCategoryId())))
                .toList();

        return new DashboardResponse(
                totalIncome,
                totalExpenses,
                totalIncome.subtract(totalExpenses),
                spendingByCategory,
                recentTransactions,
                monthlyEvolution(userId, period),
                budgetAlerts(spendingByCategory));
    }

    /**
     * Total income/expense of the period's transactions.
     */
    public BigDecimal total(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(t -> t.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Expense spend per category, including budgeted categories with no spend yet.
     * Limit and percentage are only present when the category has a budget.
     */
    public List<CategorySpend> spendingByCategory(List<Transaction> transactions, List<Budget> budgets,
                                                  Map<Long, Category> categories) {
        Map<Long, BigDecimal> spendByCategory = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(Transaction::getCategoryId,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
        Map<Long, Budget> budgetByCategory = budgets.stream()
                .collect(Collectors.toMap(Budget::getCategoryId, Function.identity(), (a, b) -> a));

        Set<Long> categoryIds = new LinkedHashSet<>(spendByCategory.keySet());
        categoryIds.addAll(budgetByCategory.keySet());

        List<CategorySpend> result = new ArrayList<>();
        for (Long categoryId : categoryIds) {
            Category category = categories.get(categoryId);
            BigDecimal spent = spendByCategory.getOrDefault(categoryId, BigDecimal.ZERO);
            Budget budget = budgetByCategory.get(categoryId);
            BigDecimal limit = budget != null ? budget.getLimitAmount() : null;
            Double percentage = limit != null ? BudgetService.percentage(spent, limit) : null;
            result.add(new CategorySpend(
                    categoryId,
                    category != null ? category.getName() : null,
                    category != null ? category.getIcon() : null,
                    category != null ? category.getColor() : null,
                    spent, limit, percentage));
        }
        result.sort(Comparator.comparing(CategorySpend::spent).reversed());
        return result;
    }

    /**
     * Categories at or above 80% of their budget. 80-99.9% → WARNING, >= 100% → EXCEEDED.
     */
    public List<BudgetAlert> budgetAlerts(List<CategorySpend> spendingByCategory) {
        return spendingByCategory.stream()
                .filter(spend -> spend.limit() != null && spend.percentage() != null
                        && spend.percentage() >= ALERT_THRESHOLD)
                .map(spend -> new BudgetAlert(spend.categoryId(), spend.categoryName(), spend.spent(),
                        spend.limit(), spend.percentage(),
                        spend.percentage() >= 100.0 ? AlertStatus.EXCEEDED : AlertStatus.WARNING))
                .toList();
    }

    private List<MonthlyPoint> monthlyEvolution(Long userId, YearMonth period) {
        YearMonth start = period.minusMonths(EVOLUTION_MONTHS - 1);
        List<Transaction> windowTransactions = transactionRepository
                .findByUserIdAndDateBetweenOrderByDateDescIdDesc(userId, start.atDay(1), period.atEndOfMonth());

        List<MonthlyPoint> evolution = new ArrayList<>();
        for (int i = 0; i < EVOLUTION_MONTHS; i++) {
            YearMonth ym = start.plusMonths(i);
            List<Transaction> ofMonth = windowTransactions.stream()
                    .filter(t -> YearMonth.from(t.getDate()).equals(ym))
                    .toList();
            evolution.add(new MonthlyPoint(
                    ym.getMonthValue(),
                    ym.getYear(),
                    String.format("%d-%02d", ym.getYear(), ym.getMonthValue()),
                    total(ofMonth, TransactionType.INCOME),
                    total(ofMonth, TransactionType.EXPENSE)));
        }
        return evolution;
    }
}
