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
 * On subsequent runs, migrates any emoji icon values to string identifiers
 * and aligns colors with the distinct chart palette.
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

    /** Palette chosen so system categories stay distinguishable in donut/pie charts. */
    private static final Map<String, String> NAME_TO_COLOR = Map.ofEntries(
            Map.entry("Alimentación", "#4ade80"),
            Map.entry("Transporte", "#60a5fa"),
            Map.entry("Vivienda", "#f97316"),
            Map.entry("Salud", "#f43f5e"),
            Map.entry("Ocio", "#a78bfa"),
            Map.entry("Ropa", "#fb7185"),
            Map.entry("Educación", "#34d399"),
            Map.entry("Suscripciones", "#818cf8"),
            Map.entry("Restaurantes", "#fbbf24"),
            Map.entry("Otros", "#94a3b8"),
            Map.entry("Sueldo", "#22d3ee"),
            Map.entry("Freelance", "#86efac"),
            Map.entry("Negocio", "#fdba74"),
            Map.entry("Inversiones", "#6ee7b7"),
            Map.entry("Otros ingresos", "#c4b5fd")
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
        migrateColors(existing);
    }

    private void seedFresh() {
        List<Category> systemCategories = List.of(
                new Category("Alimentación", "shopping-cart", NAME_TO_COLOR.get("Alimentación"), TransactionType.EXPENSE, null),
                new Category("Transporte", "car", NAME_TO_COLOR.get("Transporte"), TransactionType.EXPENSE, null),
                new Category("Vivienda", "home", NAME_TO_COLOR.get("Vivienda"), TransactionType.EXPENSE, null),
                new Category("Salud", "heart", NAME_TO_COLOR.get("Salud"), TransactionType.EXPENSE, null),
                new Category("Ocio", "gamepad", NAME_TO_COLOR.get("Ocio"), TransactionType.EXPENSE, null),
                new Category("Ropa", "shirt", NAME_TO_COLOR.get("Ropa"), TransactionType.EXPENSE, null),
                new Category("Educación", "book", NAME_TO_COLOR.get("Educación"), TransactionType.EXPENSE, null),
                new Category("Suscripciones", "tv", NAME_TO_COLOR.get("Suscripciones"), TransactionType.EXPENSE, null),
                new Category("Restaurantes", "utensils", NAME_TO_COLOR.get("Restaurantes"), TransactionType.EXPENSE, null),
                new Category("Otros", "circle", NAME_TO_COLOR.get("Otros"), TransactionType.EXPENSE, null),
                new Category("Sueldo", "wallet", NAME_TO_COLOR.get("Sueldo"), TransactionType.INCOME, null),
                new Category("Freelance", "briefcase", NAME_TO_COLOR.get("Freelance"), TransactionType.INCOME, null),
                new Category("Negocio", "building", NAME_TO_COLOR.get("Negocio"), TransactionType.INCOME, null),
                new Category("Inversiones", "trending-up", NAME_TO_COLOR.get("Inversiones"), TransactionType.INCOME, null),
                new Category("Otros ingresos", "plus-circle", NAME_TO_COLOR.get("Otros ingresos"), TransactionType.INCOME, null));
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

    private void migrateColors(List<Category> systemCategories) {
        int count = 0;
        for (Category cat : systemCategories) {
            String target = NAME_TO_COLOR.get(cat.getName());
            if (target != null && !target.equalsIgnoreCase(cat.getColor())) {
                cat.setColor(target);
                count++;
            }
        }
        if (count > 0) {
            categoryRepository.saveAll(systemCategories);
            log.info("Migrated {} system category colors to the distinct chart palette", count);
        }
    }

    /** Returns true if the string contains any non-ASCII character (i.e. an emoji). */
    private boolean isEmoji(String icon) {
        return icon.chars().anyMatch(c -> c > 127);
    }
}
