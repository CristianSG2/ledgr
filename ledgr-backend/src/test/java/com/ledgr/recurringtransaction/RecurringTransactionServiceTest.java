package com.ledgr.recurringtransaction;

import com.ledgr.category.CategoryService;
import com.ledgr.common.TransactionType;
import com.ledgr.transaction.Transaction;
import com.ledgr.transaction.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecurringTransactionServiceTest {

    private static final Long USER_ID = 1L;

    @Mock
    private RecurringTransactionRepository recurringTransactionRepository;

    @Mock
    private RecurringGenerationLogRepository generationLogRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryService categoryService;

    private RecurringTransactionService service;

    @BeforeEach
    void setUp() {
        // Fixed clock: February 2026 (28 days, not a leap year)
        Clock clock = Clock.fixed(Instant.parse("2026-02-15T12:00:00Z"), ZoneOffset.UTC);
        service = new RecurringTransactionService(recurringTransactionRepository, generationLogRepository,
                transactionRepository, categoryService, clock);
    }

    @Test
    void generatesTransactionsForActiveTemplatesOnce() {
        RecurringTransaction salary = new RecurringTransaction(USER_ID, 10L, new BigDecimal("1500.00"),
                TransactionType.INCOME, "Nómina", 10, true);
        when(generationLogRepository.existsByUserIdAndMonthAndYear(USER_ID, 2, 2026)).thenReturn(false);
        when(recurringTransactionRepository.findByUserIdAndActiveTrue(USER_ID)).thenReturn(List.of(salary));

        service.generateForCurrentMonth(USER_ID);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(captor.capture());
        Transaction generated = captor.getValue();
        assertThat(generated.getUserId()).isEqualTo(USER_ID);
        assertThat(generated.getCategoryId()).isEqualTo(10L);
        assertThat(generated.getAmount()).isEqualByComparingTo("1500.00");
        assertThat(generated.getType()).isEqualTo(TransactionType.INCOME);
        assertThat(generated.getDescription()).isEqualTo("Nómina");
        assertThat(generated.getDate()).isEqualTo(LocalDate.of(2026, 2, 10));

        ArgumentCaptor<RecurringGenerationLog> logCaptor = ArgumentCaptor.forClass(RecurringGenerationLog.class);
        verify(generationLogRepository).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getMonth()).isEqualTo(2);
        assertThat(logCaptor.getValue().getYear()).isEqualTo(2026);
    }

    @Test
    void doesNothingWhenMonthAlreadyGenerated() {
        when(generationLogRepository.existsByUserIdAndMonthAndYear(USER_ID, 2, 2026)).thenReturn(true);

        service.generateForCurrentMonth(USER_ID);

        verifyNoInteractions(transactionRepository);
        verify(recurringTransactionRepository, never()).findByUserIdAndActiveTrue(any());
        verify(generationLogRepository, never()).save(any());
    }

    @Test
    void clampsDayOfMonthToLastDayOfShorterMonths() {
        RecurringTransaction rent = new RecurringTransaction(USER_ID, 3L, new BigDecimal("800.00"),
                TransactionType.EXPENSE, "Alquiler", 31, true);
        when(generationLogRepository.existsByUserIdAndMonthAndYear(USER_ID, 2, 2026)).thenReturn(false);
        when(recurringTransactionRepository.findByUserIdAndActiveTrue(USER_ID)).thenReturn(List.of(rent));

        service.generateForCurrentMonth(USER_ID);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(captor.capture());
        assertThat(captor.getValue().getDate()).isEqualTo(LocalDate.of(2026, 2, 28));
    }

    @Test
    void logsGenerationEvenWhenThereAreNoActiveTemplates() {
        when(generationLogRepository.existsByUserIdAndMonthAndYear(USER_ID, 2, 2026)).thenReturn(false);
        when(recurringTransactionRepository.findByUserIdAndActiveTrue(USER_ID)).thenReturn(List.of());

        service.generateForCurrentMonth(USER_ID);

        verify(transactionRepository, never()).save(any());
        verify(generationLogRepository).save(any(RecurringGenerationLog.class));
    }

    @Test
    void inactiveTemplatesAreNotMaterialized() {
        // The repository query only returns active templates; verify the service
        // relies on it and saves nothing for an empty result.
        when(generationLogRepository.existsByUserIdAndMonthAndYear(USER_ID, 2, 2026)).thenReturn(false);
        when(recurringTransactionRepository.findByUserIdAndActiveTrue(USER_ID)).thenReturn(List.of());

        service.generateForCurrentMonth(USER_ID);

        verify(recurringTransactionRepository).findByUserIdAndActiveTrue(USER_ID);
        verify(transactionRepository, never()).save(any());
    }
}
