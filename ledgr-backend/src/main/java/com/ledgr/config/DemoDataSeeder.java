package com.ledgr.config;

import com.ledgr.budget.Budget;
import com.ledgr.budget.BudgetRepository;
import com.ledgr.category.Category;
import com.ledgr.category.CategoryRepository;
import com.ledgr.common.TransactionType;
import com.ledgr.recurringtransaction.RecurringGenerationLog;
import com.ledgr.recurringtransaction.RecurringGenerationLogRepository;
import com.ledgr.recurringtransaction.RecurringTransaction;
import com.ledgr.recurringtransaction.RecurringTransactionRepository;
import com.ledgr.transaction.Transaction;
import com.ledgr.transaction.TransactionRepository;
import com.ledgr.user.User;
import com.ledgr.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Order(2)
@Profile("!prod")
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final String DEMO_EMAIL = "demo@ledgr.app";

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final RecurringTransactionRepository recurringTransactionRepository;
    private final RecurringGenerationLogRepository generationLogRepository;
    private final BudgetRepository budgetRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository, CategoryRepository categoryRepository,
                          TransactionRepository transactionRepository,
                          RecurringTransactionRepository recurringTransactionRepository,
                          RecurringGenerationLogRepository generationLogRepository,
                          BudgetRepository budgetRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.recurringTransactionRepository = recurringTransactionRepository;
        this.generationLogRepository = generationLogRepository;
        this.budgetRepository = budgetRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(DEMO_EMAIL)) {
            log.info("Demo user already exists, skipping seed");
            return;
        }

        User user = new User();
        user.setName("Demo User");
        user.setEmail(DEMO_EMAIL);
        user.setPassword(passwordEncoder.encode("demo1234"));
        user = userRepository.save(user);
        final Long uid = user.getId();

        Map<String, Category> catByName = categoryRepository.findByUserIdIsNull().stream()
                .collect(Collectors.toMap(Category::getName, Function.identity()));

        seedRecurring(uid, catByName);
        seedBudgets(uid, catByName);
        seedTransactions(uid, catByName);
        // Mark the 3 past months as already generated so the recurring generator
        // doesn't duplicate the transactions we just manually seeded for those months.
        // The current month is intentionally left unlogged so the generator runs it
        // on first dashboard load and materialises the recurring entries there.
        seedPastGenerationLogs(uid);

        log.info("Demo user seeded (id={})", uid);
    }

    private void seedRecurring(Long uid, Map<String, Category> cats) {
        recurringTransactionRepository.saveAll(List.of(
                new RecurringTransaction(uid, cats.get("Sueldo").getId(),
                        bd("1800.00"), TransactionType.INCOME, "Nómina", 1, true),
                new RecurringTransaction(uid, cats.get("Vivienda").getId(),
                        bd("650.00"), TransactionType.EXPENSE, "Alquiler", 5, true),
                new RecurringTransaction(uid, cats.get("Suscripciones").getId(),
                        bd("18.00"), TransactionType.EXPENSE, "Netflix", 8, true),
                new RecurringTransaction(uid, cats.get("Ocio").getId(),
                        bd("35.00"), TransactionType.EXPENSE, "Gimnasio", 10, true)
        ));
    }

    private void seedBudgets(Long uid, Map<String, Category> cats) {
        LocalDate today = LocalDate.now();
        List<Budget> budgets = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {
            LocalDate ref = today.minusMonths(i);
            int m = ref.getMonthValue();
            int y = ref.getYear();
            budgets.add(new Budget(uid, cats.get("Alimentación").getId(),  bd("400.00"), m, y));
            budgets.add(new Budget(uid, cats.get("Transporte").getId(),    bd("100.00"), m, y));
            budgets.add(new Budget(uid, cats.get("Ocio").getId(),          bd("150.00"), m, y));
            budgets.add(new Budget(uid, cats.get("Restaurantes").getId(),  bd("200.00"), m, y));
            budgets.add(new Budget(uid, cats.get("Ropa").getId(),          bd("100.00"), m, y));
        }
        budgetRepository.saveAll(budgets);
    }

    private void seedTransactions(Long uid, Map<String, Category> cats) {
        List<Transaction> txs = new ArrayList<>();
        txs.addAll(marchTransactions(uid, cats));
        txs.addAll(aprilTransactions(uid, cats));
        txs.addAll(mayTransactions(uid, cats));
        txs.addAll(juneTransactions(uid, cats));
        transactionRepository.saveAll(txs);
    }

    // Marks past months as processed so generateForCurrentMonth skips them.
    // We manually seeded recurring items (Nómina, Alquiler, Netflix, Gimnasio)
    // inline in each past month's transaction list above.
    private void seedPastGenerationLogs(Long uid) {
        LocalDate today = LocalDate.now();
        List<RecurringGenerationLog> logs = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            LocalDate ref = today.minusMonths(i);
            logs.add(new RecurringGenerationLog(uid, ref.getMonthValue(), ref.getYear()));
        }
        generationLogRepository.saveAll(logs);
    }

    // March 2026 — recurring items included manually (covered by generation log)
    // Alimentación: 87.45 + 63.20 + 71.30 = 221.95€
    // Ocio: 35 (gimnasio) + 14.50 (cine) = 49.50€
    private List<Transaction> marchTransactions(Long uid, Map<String, Category> cats) {
        return List.of(
                tx(uid, cats, "Sueldo",        INCOME,  "1800.00", "Nómina marzo",      2026, 3,  1),
                tx(uid, cats, "Alimentación",  EXPENSE,   "87.45", "Mercadona",         2026, 3,  3),
                tx(uid, cats, "Vivienda",      EXPENSE,  "650.00", "Alquiler",          2026, 3,  5),
                tx(uid, cats, "Suscripciones", EXPENSE,   "18.00", "Netflix",           2026, 3,  8),
                tx(uid, cats, "Ocio",          EXPENSE,   "35.00", "Gimnasio",          2026, 3, 10),
                tx(uid, cats, "Transporte",    EXPENSE,   "52.30", "Gasolinera BP",     2026, 3, 12),
                tx(uid, cats, "Restaurantes",  EXPENSE,   "48.75", "La Tagliatella",    2026, 3, 14),
                tx(uid, cats, "Alimentación",  EXPENSE,   "63.20", "Lidl",              2026, 3, 16),
                tx(uid, cats, "Otros",         EXPENSE,   "34.99", "Amazon",            2026, 3, 18),
                tx(uid, cats, "Salud",         EXPENSE,   "23.45", "Farmacia",          2026, 3, 20),
                tx(uid, cats, "Ropa",          EXPENSE,   "67.90", "Zara",              2026, 3, 22),
                tx(uid, cats, "Alimentación",  EXPENSE,   "71.30", "Consum",            2026, 3, 24),
                tx(uid, cats, "Suscripciones", EXPENSE,   "10.99", "Spotify",           2026, 3, 25),
                tx(uid, cats, "Ocio",          EXPENSE,   "14.50", "Cine",              2026, 3, 27),
                tx(uid, cats, "Transporte",    EXPENSE,   "40.00", "Bus mensual",       2026, 3, 28),
                tx(uid, cats, "Restaurantes",  EXPENSE,   "21.80", "Bar tapas",         2026, 3, 29)
        );
    }

    // April 2026 — recurring items included manually (covered by generation log)
    // Alimentación: 94.60 + 58.35 + 75.90 = 228.85€
    // Ocio: 35 (gimnasio) + 28.50 (cine) = 63.50€
    private List<Transaction> aprilTransactions(Long uid, Map<String, Category> cats) {
        return List.of(
                tx(uid, cats, "Sueldo",        INCOME,  "1800.00", "Nómina abril",          2026, 4,  1),
                tx(uid, cats, "Alimentación",  EXPENSE,   "94.60", "Mercadona",             2026, 4,  2),
                tx(uid, cats, "Vivienda",      EXPENSE,  "650.00", "Alquiler",              2026, 4,  5),
                tx(uid, cats, "Freelance",     INCOME,   "320.00", "Proyecto freelance",    2026, 4,  7),
                tx(uid, cats, "Suscripciones", EXPENSE,   "18.00", "Netflix",               2026, 4,  8),
                tx(uid, cats, "Transporte",    EXPENSE,   "48.70", "Gasolinera Repsol",     2026, 4,  9),
                tx(uid, cats, "Ocio",          EXPENSE,   "35.00", "Gimnasio",              2026, 4, 10),
                tx(uid, cats, "Alimentación",  EXPENSE,   "58.35", "Consum",                2026, 4, 11),
                tx(uid, cats, "Restaurantes",  EXPENSE,   "62.40", "Restaurante italiano",  2026, 4, 13),
                tx(uid, cats, "Ropa",          EXPENSE,   "89.99", "El Corte Inglés",       2026, 4, 14),
                tx(uid, cats, "Educación",     EXPENSE,   "22.50", "Libro Amazon",          2026, 4, 16),
                tx(uid, cats, "Alimentación",  EXPENSE,   "75.90", "Carrefour",             2026, 4, 17),
                tx(uid, cats, "Ocio",          EXPENSE,   "28.50", "Noche de cine",         2026, 4, 19),
                tx(uid, cats, "Restaurantes",  EXPENSE,   "18.90", "Bar almuerzo",          2026, 4, 22),
                tx(uid, cats, "Salud",         EXPENSE,   "31.20", "Farmacia",              2026, 4, 24),
                tx(uid, cats, "Transporte",    EXPENSE,   "40.00", "Bus mensual",           2026, 4, 26),
                tx(uid, cats, "Suscripciones", EXPENSE,   "10.99", "Spotify",               2026, 4, 28)
        );
    }

    // May 2026 — recurring items included manually (covered by generation log)
    // Ocio: 35 (gimnasio) + 45 + 55 + 49 + 29 = 213€ → exceeds 150€ budget (red alert)
    private List<Transaction> mayTransactions(Long uid, Map<String, Category> cats) {
        return List.of(
                tx(uid, cats, "Sueldo",        INCOME,  "1800.00", "Nómina mayo",          2026, 5,  1),
                tx(uid, cats, "Alimentación",  EXPENSE,   "81.45", "Lidl",                 2026, 5,  2),
                tx(uid, cats, "Ocio",          EXPENSE,   "45.00", "Concierto indie",      2026, 5,  3),
                tx(uid, cats, "Vivienda",      EXPENSE,  "650.00", "Alquiler",             2026, 5,  5),
                tx(uid, cats, "Transporte",    EXPENSE,   "56.20", "Gasolinera BP",        2026, 5,  6),
                tx(uid, cats, "Suscripciones", EXPENSE,   "18.00", "Netflix",              2026, 5,  8),
                tx(uid, cats, "Ocio",          EXPENSE,   "55.00", "Festival - día 1",     2026, 5,  9),
                tx(uid, cats, "Ocio",          EXPENSE,   "35.00", "Gimnasio",             2026, 5, 10),
                tx(uid, cats, "Alimentación",  EXPENSE,   "92.30", "Carrefour",            2026, 5, 11),
                tx(uid, cats, "Restaurantes",  EXPENSE,   "78.50", "Restaurante japonés",  2026, 5, 12),
                tx(uid, cats, "Otros",         EXPENSE,   "43.99", "Amazon gadget",        2026, 5, 14),
                tx(uid, cats, "Ocio",          EXPENSE,   "49.00", "Festival - día 2",     2026, 5, 16),
                tx(uid, cats, "Alimentación",  EXPENSE,   "67.80", "Mercadona",            2026, 5, 18),
                tx(uid, cats, "Restaurantes",  EXPENSE,   "32.60", "Bar tapas",            2026, 5, 20),
                tx(uid, cats, "Transporte",    EXPENSE,   "40.00", "Bus mensual",          2026, 5, 22),
                tx(uid, cats, "Suscripciones", EXPENSE,   "10.99", "Spotify",              2026, 5, 23),
                tx(uid, cats, "Ropa",          EXPENSE,   "54.90", "Camisetas verano",     2026, 5, 24),
                tx(uid, cats, "Salud",         EXPENSE,   "18.75", "Farmacia",             2026, 5, 26),
                tx(uid, cats, "Ocio",          EXPENSE,   "29.00", "Escape room",          2026, 5, 28),
                tx(uid, cats, "Restaurantes",  EXPENSE,   "45.30", "Restaurante especial", 2026, 5, 30)
        );
    }

    // June 2026 — NO recurring items: the generator creates them on first dashboard load.
    // Alimentación: 89.30 + 78.60 + 94.20 + 79.40 = 341.50€ (~85% of 400€, yellow)
    // Restaurantes: 67.80 + 24.30 = 92.10€ (<50% of 200€, green)
    // Ocio: 0€ manual; generator will add Gimnasio 35€ (well under 150€)
    private List<Transaction> juneTransactions(Long uid, Map<String, Category> cats) {
        return List.of(
                tx(uid, cats, "Alimentación",  EXPENSE,   "89.30", "Mercadona",             2026, 6,  2),
                tx(uid, cats, "Transporte",    EXPENSE,   "61.40", "Gasolinera Repsol",     2026, 6,  3),
                tx(uid, cats, "Alimentación",  EXPENSE,   "78.60", "Consum",                2026, 6,  6),
                tx(uid, cats, "Restaurantes",  EXPENSE,   "67.80", "Restaurante italiano",  2026, 6,  9),
                tx(uid, cats, "Alimentación",  EXPENSE,   "94.20", "Lidl",                  2026, 6, 11),
                tx(uid, cats, "Suscripciones", EXPENSE,   "10.99", "Spotify",               2026, 6, 12),
                tx(uid, cats, "Educación",     EXPENSE,   "28.50", "Amazon libros",         2026, 6, 13),
                tx(uid, cats, "Alimentación",  EXPENSE,   "79.40", "Carrefour",             2026, 6, 14),
                tx(uid, cats, "Salud",         EXPENSE,   "26.80", "Farmacia",              2026, 6, 15),
                tx(uid, cats, "Restaurantes",  EXPENSE,   "24.30", "Bar tapas",             2026, 6, 16)
        );
    }

    private Transaction tx(Long uid, Map<String, Category> cats, String catName,
                           TransactionType type, String amount, String description,
                           int year, int month, int day) {
        return new Transaction(uid, cats.get(catName).getId(), bd(amount), type, description,
                LocalDate.of(year, month, day));
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    private static final TransactionType INCOME  = TransactionType.INCOME;
    private static final TransactionType EXPENSE = TransactionType.EXPENSE;
}
