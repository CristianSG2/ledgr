package com.ledgr.dashboard;

import com.ledgr.budget.BudgetService;
import com.ledgr.dashboard.dto.DashboardResponse.AlertStatus;
import com.ledgr.dashboard.dto.DashboardResponse.BudgetAlert;
import com.ledgr.dashboard.dto.DashboardResponse.CategorySpend;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BudgetAlertTest {

    private final DashboardService service =
            new DashboardService(null, null, null, null, Clock.systemDefaultZone());

    @Test
    void noAlertBelowEightyPercent() {
        List<BudgetAlert> alerts = service.budgetAlerts(List.of(spend(1L, "79.90", "100.00")));
        assertThat(alerts).isEmpty();
    }

    @Test
    void warningAtExactlyEightyPercent() {
        List<BudgetAlert> alerts = service.budgetAlerts(List.of(spend(1L, "80.00", "100.00")));
        assertThat(alerts).hasSize(1);
        assertThat(alerts.getFirst().status()).isEqualTo(AlertStatus.WARNING);
        assertThat(alerts.getFirst().percentage()).isEqualTo(80.0);
    }

    @Test
    void warningJustBelowOneHundredPercent() {
        List<BudgetAlert> alerts = service.budgetAlerts(List.of(spend(1L, "99.90", "100.00")));
        assertThat(alerts).hasSize(1);
        assertThat(alerts.getFirst().status()).isEqualTo(AlertStatus.WARNING);
    }

    @Test
    void exceededAtExactlyOneHundredPercent() {
        List<BudgetAlert> alerts = service.budgetAlerts(List.of(spend(1L, "100.00", "100.00")));
        assertThat(alerts).hasSize(1);
        assertThat(alerts.getFirst().status()).isEqualTo(AlertStatus.EXCEEDED);
    }

    @Test
    void exceededWhenOverBudget() {
        List<BudgetAlert> alerts = service.budgetAlerts(List.of(spend(1L, "150.00", "100.00")));
        assertThat(alerts).hasSize(1);
        assertThat(alerts.getFirst().status()).isEqualTo(AlertStatus.EXCEEDED);
        assertThat(alerts.getFirst().percentage()).isEqualTo(150.0);
    }

    @Test
    void categoriesWithoutBudgetNeverAlert() {
        CategorySpend noBudget = new CategorySpend(1L, "Ocio", "🎮", "#fff",
                new BigDecimal("999.00"), null, null);
        assertThat(service.budgetAlerts(List.of(noBudget))).isEmpty();
    }

    @Test
    void mixedSpendingsOnlyAlertWhereApplicable() {
        List<BudgetAlert> alerts = service.budgetAlerts(List.of(
                spend(1L, "10.00", "100.00"),
                spend(2L, "85.00", "100.00"),
                spend(3L, "120.00", "100.00")));
        assertThat(alerts).hasSize(2);
        assertThat(alerts).extracting(BudgetAlert::status)
                .containsExactlyInAnyOrder(AlertStatus.WARNING, AlertStatus.EXCEEDED);
    }

    @Test
    void percentageIsRoundedToOneDecimal() {
        double percentage = BudgetService.percentage(new BigDecimal("33.33"), new BigDecimal("99.99"));
        assertThat(percentage).isEqualTo(33.3);
    }

    @Test
    void percentageIsZeroForZeroLimit() {
        assertThat(BudgetService.percentage(new BigDecimal("50.00"), BigDecimal.ZERO)).isEqualTo(0.0);
    }

    private static CategorySpend spend(Long categoryId, String spent, String limit) {
        BigDecimal spentAmount = new BigDecimal(spent);
        BigDecimal limitAmount = new BigDecimal(limit);
        return new CategorySpend(categoryId, "Categoría " + categoryId, "🛒", "#fff",
                spentAmount, limitAmount, BudgetService.percentage(spentAmount, limitAmount));
    }
}
