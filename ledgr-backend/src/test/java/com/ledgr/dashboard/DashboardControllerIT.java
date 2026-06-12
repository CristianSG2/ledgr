package com.ledgr.dashboard;

import com.fasterxml.jackson.databind.JsonNode;
import com.ledgr.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DashboardControllerIT extends BaseIntegrationTest {

    private final YearMonth currentMonth = YearMonth.now();

    @Test
    void returnsAggregatedSummaryForTheMonth() throws Exception {
        String token = registerAndGetToken("Dash Summary", "dash.summary@test.com");
        long salaryId = categoryIdByName(token, "Sueldo");
        long foodId = categoryIdByName(token, "Alimentación");
        long transportId = categoryIdByName(token, "Transporte");

        addTransaction(token, salaryId, "2000.00", "INCOME", day(1));
        addTransaction(token, foodId, "300.00", "EXPENSE", day(5));
        addTransaction(token, transportId, "150.00", "EXPENSE", day(8));
        addBudget(token, foodId, "350.00");
        addBudget(token, transportId, "100.00");

        MvcResult result = mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = readBody(result);

        assertThat(body.get("totalIncome").decimalValue()).isEqualByComparingTo(new BigDecimal("2000"));
        assertThat(body.get("totalExpenses").decimalValue()).isEqualByComparingTo(new BigDecimal("450"));
        assertThat(body.get("balance").decimalValue()).isEqualByComparingTo(new BigDecimal("1550"));

        assertThat(body.get("spendingByCategory")).hasSize(2);
        assertThat(body.get("recentTransactions")).hasSize(3);
        assertThat(body.get("monthlyEvolution")).hasSize(6);

        // Alimentación at 300/350 = 85.7% → WARNING; Transporte at 150/100 = 150% → EXCEEDED
        JsonNode alerts = body.get("budgetAlerts");
        assertThat(alerts).hasSize(2);
        assertThat(alertStatus(alerts, foodId)).isEqualTo("WARNING");
        assertThat(alertStatus(alerts, transportId)).isEqualTo("EXCEEDED");
    }

    @Test
    void recentTransactionsAreCappedAtFive() throws Exception {
        String token = registerAndGetToken("Dash Recent", "dash.recent@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        for (int i = 1; i <= 7; i++) {
            addTransaction(token, foodId, "10.00", "EXPENSE", day(i));
        }

        mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recentTransactions.length()").value(5));
    }

    @Test
    void generatesRecurringTransactionsLazilyAndOnlyOnce() throws Exception {
        String token = registerAndGetToken("Dash Recurring", "dash.recurring@test.com");
        long subsId = categoryIdByName(token, "Suscripciones");

        mockMvc.perform(post("/api/recurring")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"amount":15.99,"type":"EXPENSE","description":"Streaming","dayOfMonth":1}
                                """.formatted(subsId)))
                .andExpect(status().isCreated());

        MvcResult first = mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(readBody(first).get("totalExpenses").decimalValue())
                .isEqualByComparingTo(new BigDecimal("15.99"));

        // A second call must not duplicate the generated transaction.
        MvcResult second = mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(readBody(second).get("totalExpenses").decimalValue())
                .isEqualByComparingTo(new BigDecimal("15.99"));

        // And the generated transaction is a regular one, visible in the list.
        mockMvc.perform(get("/api/transactions").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("Streaming"));
    }

    @Test
    void inactiveRecurringTransactionsAreNotGenerated() throws Exception {
        String token = registerAndGetToken("Dash Inactive", "dash.inactive@test.com");
        long subsId = categoryIdByName(token, "Suscripciones");

        mockMvc.perform(post("/api/recurring")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"amount":9.99,"type":"EXPENSE","description":"Pausada","dayOfMonth":1,"active":false}
                                """.formatted(subsId)))
                .andExpect(status().isCreated());

        MvcResult result = mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(readBody(result).get("totalExpenses").decimalValue())
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    private String day(int dayOfMonth) {
        return currentMonth.atDay(Math.min(dayOfMonth, currentMonth.lengthOfMonth())).toString();
    }

    private void addTransaction(String token, long categoryId, String amount, String type, String date)
            throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"amount":%s,"type":"%s","description":"seed","date":"%s"}
                                """.formatted(categoryId, amount, type, date)))
                .andExpect(status().isCreated());
    }

    private void addBudget(String token, long categoryId, String limit) throws Exception {
        mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"limitAmount":%s,"month":%d,"year":%d}
                                """.formatted(categoryId, limit, currentMonth.getMonthValue(), currentMonth.getYear())))
                .andExpect(status().isCreated());
    }

    private String alertStatus(JsonNode alerts, long categoryId) {
        for (JsonNode alert : alerts) {
            if (alert.get("categoryId").asLong() == categoryId) {
                return alert.get("status").asText();
            }
        }
        throw new IllegalStateException("No alert for category " + categoryId);
    }
}
