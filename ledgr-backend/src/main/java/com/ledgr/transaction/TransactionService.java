package com.ledgr.transaction;

import com.ledgr.category.Category;
import com.ledgr.category.CategoryRepository;
import com.ledgr.category.CategoryService;
import com.ledgr.common.TransactionType;
import com.ledgr.config.exception.NotFoundException;
import com.ledgr.recurringtransaction.RecurringTransactionService;
import com.ledgr.transaction.dto.TransactionRequest;
import com.ledgr.transaction.dto.TransactionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;
    private final RecurringTransactionService recurringTransactionService;
    private final Clock clock;

    public TransactionService(TransactionRepository transactionRepository,
                              CategoryRepository categoryRepository,
                              CategoryService categoryService,
                              RecurringTransactionService recurringTransactionService,
                              Clock clock) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
        this.recurringTransactionService = recurringTransactionService;
        this.clock = clock;
    }

    @Transactional
    public List<TransactionResponse> list(Long userId, Integer month, Integer year, Long categoryId,
                                          TransactionType type) {
        recurringTransactionService.generateForCurrentMonth(userId);

        YearMonth now = YearMonth.now(clock);
        YearMonth period = YearMonth.of(year != null ? year : now.getYear(),
                month != null ? month : now.getMonthValue());

        Map<Long, Category> categories = categoriesById(userId);
        return transactionRepository
                .findByUserIdAndDateBetweenOrderByDateDescIdDesc(userId, period.atDay(1), period.atEndOfMonth())
                .stream()
                .filter(t -> categoryId == null || t.getCategoryId().equals(categoryId))
                .filter(t -> type == null || t.getType() == type)
                .map(t -> TransactionResponse.from(t, categories.get(t.getCategoryId())))
                .toList();
    }

    @Transactional
    public TransactionResponse create(Long userId, TransactionRequest request) {
        Category category = categoryService.getVisibleCategory(userId, request.categoryId());
        Transaction transaction = new Transaction(userId, request.categoryId(), request.amount(), request.type(),
                request.description(), request.date());
        return TransactionResponse.from(transactionRepository.save(transaction), category);
    }

    @Transactional
    public TransactionResponse update(Long userId, Long id, TransactionRequest request) {
        Transaction transaction = findOwned(userId, id);
        Category category = categoryService.getVisibleCategory(userId, request.categoryId());
        transaction.setCategoryId(request.categoryId());
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setDescription(request.description());
        transaction.setDate(request.date());
        return TransactionResponse.from(transactionRepository.save(transaction), category);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        transactionRepository.delete(findOwned(userId, id));
    }

    private Transaction findOwned(Long userId, Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction not found"));
        if (!transaction.getUserId().equals(userId)) {
            throw new NotFoundException("Transaction not found");
        }
        return transaction;
    }

    private Map<Long, Category> categoriesById(Long userId) {
        return categoryRepository.findAllVisibleToUser(userId).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));
    }
}
