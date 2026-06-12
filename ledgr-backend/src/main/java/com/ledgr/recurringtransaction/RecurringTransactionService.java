package com.ledgr.recurringtransaction;

import com.ledgr.category.Category;
import com.ledgr.category.CategoryService;
import com.ledgr.config.exception.NotFoundException;
import com.ledgr.recurringtransaction.dto.RecurringTransactionRequest;
import com.ledgr.recurringtransaction.dto.RecurringTransactionResponse;
import com.ledgr.transaction.Transaction;
import com.ledgr.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class RecurringTransactionService {

    private final RecurringTransactionRepository recurringTransactionRepository;
    private final RecurringGenerationLogRepository generationLogRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    private final Clock clock;

    public RecurringTransactionService(RecurringTransactionRepository recurringTransactionRepository,
                                       RecurringGenerationLogRepository generationLogRepository,
                                       TransactionRepository transactionRepository,
                                       CategoryService categoryService,
                                       Clock clock) {
        this.recurringTransactionRepository = recurringTransactionRepository;
        this.generationLogRepository = generationLogRepository;
        this.transactionRepository = transactionRepository;
        this.categoryService = categoryService;
        this.clock = clock;
    }

    /**
     * Materializes the user's active recurring transactions as regular transactions
     * for the current month, at most once per user and month. Called lazily from
     * the transactions and dashboard endpoints (no cron needed).
     */
    @Transactional
    public void generateForCurrentMonth(Long userId) {
        YearMonth current = YearMonth.now(clock);
        if (generationLogRepository.existsByUserIdAndMonthAndYear(userId, current.getMonthValue(), current.getYear())) {
            return;
        }
        List<RecurringTransaction> recurring = recurringTransactionRepository.findByUserIdAndActiveTrue(userId);
        for (RecurringTransaction template : recurring) {
            // Clamp e.g. day 31 to the last day of shorter months.
            int day = Math.min(template.getDayOfMonth(), current.lengthOfMonth());
            LocalDate date = current.atDay(day);
            transactionRepository.save(new Transaction(userId, template.getCategoryId(), template.getAmount(),
                    template.getType(), template.getDescription(), date));
        }
        generationLogRepository.save(new RecurringGenerationLog(userId, current.getMonthValue(), current.getYear()));
    }

    @Transactional(readOnly = true)
    public List<RecurringTransactionResponse> list(Long userId) {
        return recurringTransactionRepository.findByUserIdOrderById(userId).stream()
                .map(recurring -> RecurringTransactionResponse.from(recurring,
                        categoryService.getVisibleCategory(userId, recurring.getCategoryId())))
                .toList();
    }

    @Transactional
    public RecurringTransactionResponse create(Long userId, RecurringTransactionRequest request) {
        Category category = categoryService.getVisibleCategory(userId, request.categoryId());
        RecurringTransaction recurring = new RecurringTransaction(userId, request.categoryId(), request.amount(),
                request.type(), request.description(), request.dayOfMonth(),
                request.active() == null || request.active());
        return RecurringTransactionResponse.from(recurringTransactionRepository.save(recurring), category);
    }

    @Transactional
    public RecurringTransactionResponse update(Long userId, Long id, RecurringTransactionRequest request) {
        RecurringTransaction recurring = findOwned(userId, id);
        Category category = categoryService.getVisibleCategory(userId, request.categoryId());
        recurring.setCategoryId(request.categoryId());
        recurring.setAmount(request.amount());
        recurring.setType(request.type());
        recurring.setDescription(request.description());
        recurring.setDayOfMonth(request.dayOfMonth());
        if (request.active() != null) {
            recurring.setActive(request.active());
        }
        return RecurringTransactionResponse.from(recurringTransactionRepository.save(recurring), category);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        recurringTransactionRepository.delete(findOwned(userId, id));
    }

    private RecurringTransaction findOwned(Long userId, Long id) {
        RecurringTransaction recurring = recurringTransactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recurring transaction not found"));
        if (!recurring.getUserId().equals(userId)) {
            throw new NotFoundException("Recurring transaction not found");
        }
        return recurring;
    }
}
