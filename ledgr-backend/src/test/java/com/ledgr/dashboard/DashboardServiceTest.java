package com.ledgr.dashboard;

import com.ledgr.budget.Budget;
import com.ledgr.budget.BudgetRepository;
import com.ledgr.category.Category;
import com.ledgr.category.CategoryRepository;
import com.ledgr.common.TransactionType;
import com.ledgr.dashboard.dto.DashboardResponse;
import com.ledgr.dashboard.dto.DashboardResponse.CategorySpend;
import com.ledgr.dashboard.dto.DashboardResponse.MonthlyPoint;
import com.ledgr.recurringtransaction.RecurringTransactionService;
import com.ledgr.transaction.Transaction;
import com.ledgr.transaction.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    private static final Long USER_ID = 1L;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private RecurringTransactionService recurringTransactionService;

    private DashboardService service;

    private final Category food = category(10L, "Alimentación", TransactionType.EXPENSE);
    private final Category transport = category(11L, "Transporte", TransactionType.EXPENSE);
    private final Category salary = category(20L, "Sueldo", TransactionType.INCOME);

    @BeforeEach
    void setUp() {
        // Fixed clock: June 2026
        Clock clock = Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);
        service = new DashboardService(transactionRepository, budgetRepository, categoryRepository,
                recurringTransactionService, clock);
    }

    @Test
    void computesTotalsAndBalanceForTheMonth() {
        List<Transaction> juneTransactions = List.of(
                tx(salary, "3000.00", TransactionType.INCOME, LocalDate.of(2026, 6, 1)),
                tx(food, "250.50", TransactionType.EXPENSE, LocalDate.of(2026, 6, 5)),
                tx(transport, "100.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 8)));
        stubRepositories(juneTransactions, List.of());

        DashboardResponse response = service.getDashboard(USER_ID, 6, 2026);

        assertThat(response.totalIncome()).isEqualByComparingTo("3000.00");
        assertThat(response.totalExpenses()).isEqualByComparingTo("350.50");
        assertThat(response.balance()).isEqualByComparingTo("2649.50");
        verify(recurringTransactionService).generateForCurrentMonth(USER_ID);
    }

    @Test
    void groupsSpendingByCategoryWithBudgetLimitsAndPercentages() {
        List<Transaction> juneTransactions = List.of(
                tx(food, "150.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 2)),
                tx(food, "90.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 9)),
                tx(transport, "60.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 4)),
                tx(salary, "2000.00", TransactionType.INCOME, LocalDate.of(2026, 6, 1)));
        Budget foodBudget = new Budget(USER_ID, food.getId(), new BigDecimal("300.00"), 6, 2026);
        stubRepositories(juneTransactions, List.of(foodBudget));

        DashboardResponse response = service.getDashboard(USER_ID, 6, 2026);

        assertThat(response.spendingByCategory()).hasSize(2);
        CategorySpend foodSpend = byCategory(response.spendingByCategory(), food.getId());
        assertThat(foodSpend.spent()).isEqualByComparingTo("240.00");
        assertThat(foodSpend.limit()).isEqualByComparingTo("300.00");
        assertThat(foodSpend.percentage()).isEqualTo(80.0);

        CategorySpend transportSpend = byCategory(response.spendingByCategory(), transport.getId());
        assertThat(transportSpend.spent()).isEqualByComparingTo("60.00");
        assertThat(transportSpend.limit()).isNull();
        assertThat(transportSpend.percentage()).isNull();
    }

    @Test
    void includesBudgetedCategoriesWithNoSpendYet() {
        Budget foodBudget = new Budget(USER_ID, food.getId(), new BigDecimal("300.00"), 6, 2026);
        stubRepositories(List.of(), List.of(foodBudget));

        DashboardResponse response = service.getDashboard(USER_ID, 6, 2026);

        CategorySpend foodSpend = byCategory(response.spendingByCategory(), food.getId());
        assertThat(foodSpend.spent()).isEqualByComparingTo("0");
        assertThat(foodSpend.percentage()).isEqualTo(0.0);
    }

    @Test
    void buildsSixMonthEvolutionWindow() {
        List<Transaction> windowTransactions = List.of(
                tx(salary, "2000.00", TransactionType.INCOME, LocalDate.of(2026, 1, 10)),
                tx(food, "500.00", TransactionType.EXPENSE, LocalDate.of(2026, 3, 15)),
                tx(salary, "2100.00", TransactionType.INCOME, LocalDate.of(2026, 6, 1)));
        when(transactionRepository.findByUserIdAndDateBetweenOrderByDateDescIdDesc(eq(USER_ID), any(), any()))
                .thenAnswer(invocation -> {
                    LocalDate start = invocation.getArgument(1);
                    LocalDate end = invocation.getArgument(2);
                    return windowTransactions.stream()
                            .filter(t -> !t.getDate().isBefore(start) && !t.getDate().isAfter(end))
                            .toList();
                });
        when(budgetRepository.findByUserIdAndMonthAndYearOrderById(anyLong(), eq(6), eq(2026)))
                .thenReturn(List.of());
        when(categoryRepository.findAllVisibleToUser(USER_ID)).thenReturn(List.of(food, transport, salary));

        DashboardResponse response = service.getDashboard(USER_ID, 6, 2026);

        List<MonthlyPoint> evolution = response.monthlyEvolution();
        assertThat(evolution).hasSize(6);
        assertThat(evolution.getFirst().label()).isEqualTo("2026-01");
        assertThat(evolution.getLast().label()).isEqualTo("2026-06");
        assertThat(evolution.getFirst().income()).isEqualByComparingTo("2000.00");
        assertThat(evolution.get(2).expenses()).isEqualByComparingTo("500.00");
        assertThat(evolution.getLast().income()).isEqualByComparingTo("2100.00");
        // months without activity are zeroed
        assertThat(evolution.get(1).income()).isEqualByComparingTo("0");
        assertThat(evolution.get(1).expenses()).isEqualByComparingTo("0");
    }

    @Test
    void recentTransactionsComeFromTheSelectedMonthCappedAtFive() {
        List<Transaction> juneTransactions = List.of(
                tx(food, "10.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 7)),
                tx(food, "20.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 6)),
                tx(food, "30.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 5)),
                tx(food, "40.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 4)),
                tx(food, "50.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 3)),
                tx(food, "60.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 2)),
                tx(food, "70.00", TransactionType.EXPENSE, LocalDate.of(2026, 6, 1)));
        stubRepositories(juneTransactions, List.of());

        DashboardResponse response = service.getDashboard(USER_ID, 6, 2026);

        assertThat(response.recentTransactions()).hasSize(5);
        assertThat(response.recentTransactions().getFirst().date()).isEqualTo(LocalDate.of(2026, 6, 7));
        assertThat(response.recentTransactions().getLast().date()).isEqualTo(LocalDate.of(2026, 6, 3));
    }

    @Test
    void defaultsToCurrentMonthWhenNoPeriodGiven() {
        stubRepositories(List.of(), List.of());

        DashboardResponse response = service.getDashboard(USER_ID, null, null);

        assertThat(response.monthlyEvolution().getLast().label()).isEqualTo("2026-06");
    }

    private void stubRepositories(List<Transaction> monthTransactions, List<Budget> budgets) {
        // Same stub serves the month query and the evolution window query: the
        // service filters by YearMonth itself, and all fixture dates are in range.
        when(transactionRepository.findByUserIdAndDateBetweenOrderByDateDescIdDesc(eq(USER_ID), any(), any()))
                .thenReturn(monthTransactions);
        when(budgetRepository.findByUserIdAndMonthAndYearOrderById(eq(USER_ID), eq(6), eq(2026)))
                .thenReturn(budgets);
        when(categoryRepository.findAllVisibleToUser(USER_ID)).thenReturn(List.of(food, transport, salary));
    }

    private static Category category(Long id, String name, TransactionType type) {
        Category category = new Category(name, "x", "#fff", type, null);
        category.setId(id);
        return category;
    }

    private static Transaction tx(Category category, String amount, TransactionType type, LocalDate date) {
        return new Transaction(USER_ID, category.getId(), new BigDecimal(amount), type, null, date);
    }

    private static CategorySpend byCategory(List<CategorySpend> spends, Long categoryId) {
        return spends.stream().filter(s -> s.categoryId().equals(categoryId)).findFirst().orElseThrow();
    }
}
