package com.ledgr.config;

import com.ledgr.category.Category;
import com.ledgr.category.CategoryRepository;
import com.ledgr.common.TransactionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Seeds the system categories (userId = null) on first run.
 * On subsequent runs, migrates any emoji icon values to string identifiers.
 */
@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final Map<String, String> NAME_TO_ICON = Map.ofEntries(
            Map.entry("Alimentación", "shopping-cart"),
            Map.entry("Transporte", "car"),
            Map.entry("Vivienda", "home"),
            Map.entry("Salud", "heart"),
            Map.entry("Ocio", "gamepad"),
            Map.entry("Ropa", "shirt"),
            Map.entry("Educación", "book"),
            Map.entry("Suscripciones", "tv"),
            Map.entry("Restaurantes", "utensils"),
            Map.entry("Otros", "circle"),
            Map.entry("Sueldo", "wallet"),
            Map.entry("Freelance", "briefcase"),
            Map.entry("Negocio", "building"),
            Map.entry("Inversiones", "trending-up"),
            Map.entry("Otros ingresos", "plus-circle")
    );

    private final CategoryRepository categoryRepository;

    public DataInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        List<Category> existing = categoryRepository.findByUserIdIsNull();
        if (existing.isEmpty()) {
            seedFresh();
            return;
        }
        migrateEmojiIcons(existing);
    }

    private void seedFresh() {
        List<Category> systemCategories = List.of(
                new Category("Alimentación", "shopping-cart", "#34d399", TransactionType.EXPENSE, null),
                new Category("Transporte", "car", "#60a5fa", TransactionType.EXPENSE, null),
                new Category("Vivienda", "home", "#f59e0b", TransactionType.EXPENSE, null),
                new Category("Salud", "heart", "#f87171", TransactionType.EXPENSE, null),
                new Category("Ocio", "gamepad", "#a78bfa", TransactionType.EXPENSE, null),
                new Category("Ropa", "shirt", "#f472b6", TransactionType.EXPENSE, null),
                new Category("Educación", "book", "#38bdf8", TransactionType.EXPENSE, null),
                new Category("Suscripciones", "tv", "#fb923c", TransactionType.EXPENSE, null),
                new Category("Restaurantes", "utensils", "#fbbf24", TransactionType.EXPENSE, null),
                new Category("Otros", "circle", "#94a3b8", TransactionType.EXPENSE, null),
                new Category("Sueldo", "wallet", "#6ee7b7", TransactionType.INCOME, null),
                new Category("Freelance", "briefcase", "#5eead4", TransactionType.INCOME, null),
                new Category("Negocio", "building", "#86efac", TransactionType.INCOME, null),
                new Category("Inversiones", "trending-up", "#4ade80", TransactionType.INCOME, null),
                new Category("Otros ingresos", "plus-circle", "#a3e635", TransactionType.INCOME, null));
        categoryRepository.saveAll(systemCategories);
        log.info("Seeded {} system categories", systemCategories.size());
    }

    private void migrateEmojiIcons(List<Category> systemCategories) {
        int count = 0;
        for (Category cat : systemCategories) {
            if (isEmoji(cat.getIcon())) {
                String identifier = NAME_TO_ICON.get(cat.getName());
                if (identifier != null) {
                    cat.setIcon(identifier);
                    count++;
                }
            }
        }
        if (count > 0) {
            categoryRepository.saveAll(systemCategories);
            log.info("Migrated {} system category icons from emoji to identifiers", count);
        }
    }

    /** Returns true if the string contains any non-ASCII character (i.e. an emoji). */
    private boolean isEmoji(String icon) {
        return icon.chars().anyMatch(c -> c > 127);
    }
}
