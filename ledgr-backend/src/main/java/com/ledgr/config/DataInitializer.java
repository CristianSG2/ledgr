package com.ledgr.config;

import com.ledgr.category.Category;
import com.ledgr.category.CategoryRepository;
import com.ledgr.common.TransactionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds the system categories (userId = null) on first run.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoryRepository categoryRepository;

    public DataInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.countByUserIdIsNull() > 0) {
            return;
        }
        List<Category> systemCategories = List.of(
                new Category("Alimentación", "🛒", "#34d399", TransactionType.EXPENSE, null),
                new Category("Transporte", "🚗", "#60a5fa", TransactionType.EXPENSE, null),
                new Category("Vivienda", "🏠", "#f59e0b", TransactionType.EXPENSE, null),
                new Category("Salud", "💊", "#f87171", TransactionType.EXPENSE, null),
                new Category("Ocio", "🎮", "#a78bfa", TransactionType.EXPENSE, null),
                new Category("Ropa", "👕", "#f472b6", TransactionType.EXPENSE, null),
                new Category("Educación", "📚", "#38bdf8", TransactionType.EXPENSE, null),
                new Category("Suscripciones", "📺", "#fb923c", TransactionType.EXPENSE, null),
                new Category("Restaurantes", "🍽️", "#fbbf24", TransactionType.EXPENSE, null),
                new Category("Otros", "📦", "#94a3b8", TransactionType.EXPENSE, null),
                new Category("Sueldo", "💼", "#6ee7b7", TransactionType.INCOME, null),
                new Category("Freelance", "💻", "#5eead4", TransactionType.INCOME, null),
                new Category("Negocio", "🏪", "#86efac", TransactionType.INCOME, null),
                new Category("Inversiones", "📈", "#4ade80", TransactionType.INCOME, null),
                new Category("Otros ingresos", "💰", "#a3e635", TransactionType.INCOME, null));
        categoryRepository.saveAll(systemCategories);
        log.info("Seeded {} system categories", systemCategories.size());
    }
}
