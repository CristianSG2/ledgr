package com.ledgr.budget;

import com.ledgr.budget.dto.BudgetRequest;
import com.ledgr.budget.dto.BudgetResponse;
import com.ledgr.category.Category;
import com.ledgr.category.CategoryRepository;
import com.ledgr.category.CategoryService;
import com.ledgr.common.TransactionType;
import com.ledgr.config.exception.BadRequestException;
import com.ledgr.config.exception.ConflictException;
import com.ledgr.config.exception.NotFoundException;
import com.ledgr.transaction.Transaction;
import com.ledgr.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;
    private final Clock clock;

    public BudgetService(BudgetRepository budgetRepository,
                         TransactionRepository transactionRepository,
                         CategoryRepository categoryRepository,
                         CategoryService categoryService,
                         Clock clock) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> list(Long userId, Integer month, Integer year) {
        YearMonth now = YearMonth.now(clock);
        YearMonth period = YearMonth.of(year != null ? year : now.getYear(),
                month != null ? month : now.getMonthValue());

        List<Budget> budgets = budgetRepository
                .findByUserIdAndMonthAndYearOrderById(userId, period.getMonthValue(), period.getYear());
        Map<Long, BigDecimal> spendByCategory = expenseSpendByCategory(userId, period);
        Map<Long, Category> categories = categoryRepository.findAllVisibleToUser(userId).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));

        return budgets.stream()
                .map(budget -> toResponse(budget, categories.get(budget.getCategoryId()),
                        spendByCategory.getOrDefault(budget.getCategoryId(), BigDecimal.ZERO)))
                .toList();
    }

    @Transactional
    public BudgetResponse create(Long userId, BudgetRequest request) {
        Category category = categoryService.getVisibleCategory(userId, request.categoryId());
        if (category.getType() != TransactionType.EXPENSE) {
            throw new BadRequestException("Budgets can only be set on expense categories");
        }
        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(userId, request.categoryId(),
                request.month(), request.year())) {
            throw new ConflictException("A budget for this category and month already exists");
        }
        Budget budget = budgetRepository.save(new Budget(userId, request.categoryId(), request.limitAmount(),
                request.month(), request.year()));
        BigDecimal spent = expenseSpendByCategory(userId, YearMonth.of(budget.getYear(), budget.getMonth()))
                .getOrDefault(budget.getCategoryId(), BigDecimal.ZERO);
        return toResponse(budget, category, spent);
    }

    @Transactional
    public BudgetResponse update(Long userId, Long id, BudgetRequest request) {
        Budget budget = findOwned(userId, id);
        Category category = categoryService.getVisibleCategory(userId, request.categoryId());
        if (category.getType() != TransactionType.EXPENSE) {
            throw new BadRequestException("Budgets can only be set on expense categories");
        }
        boolean keyChanged = !budget.getCategoryId().equals(request.categoryId())
                || budget.getMonth() != request.month() || budget.getYear() != request.year();
        if (keyChanged && budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(userId, request.categoryId(),
                request.month(), request.year())) {
            throw new ConflictException("A budget for this category and month already exists");
        }
        budget.setCategoryId(request.categoryId());
        budget.setLimitAmount(request.limitAmount());
        budget.setMonth(request.month());
        budget.setYear(request.year());
        budget = budgetRepository.save(budget);
        BigDecimal spent = expenseSpendByCategory(userId, YearMonth.of(budget.getYear(), budget.getMonth()))
                .getOrDefault(budget.getCategoryId(), BigDecimal.ZERO);
        return toResponse(budget, category, spent);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        budgetRepository.delete(findOwned(userId, id));
    }

    public static double percentage(BigDecimal spent, BigDecimal limit) {
        if (limit == null || limit.signum() == 0) {
            return 0;
        }
        return spent.multiply(BigDecimal.valueOf(100))
                .divide(limit, 1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private Budget findOwned(Long userId, Long id) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Budget not found"));
        if (!budget.getUserId().equals(userId)) {
            throw new NotFoundException("Budget not found");
        }
        return budget;
    }

    private Map<Long, BigDecimal> expenseSpendByCategory(Long userId, YearMonth period) {
        return transactionRepository
                .findByUserIdAndDateBetweenOrderByDateDescIdDesc(userId, period.atDay(1), period.atEndOfMonth())
                .stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(Transaction::getCategoryId,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
    }

    private BudgetResponse toResponse(Budget budget, Category category, BigDecimal spent) {
        return new BudgetResponse(
                budget.getId(),
                budget.getCategoryId(),
                category != null ? category.getName() : null,
                category != null ? category.getIcon() : null,
                category != null ? category.getColor() : null,
                budget.getLimitAmount(),
                budget.getMonth(),
                budget.getYear(),
                spent,
                percentage(spent, budget.getLimitAmount()));
    }
}
