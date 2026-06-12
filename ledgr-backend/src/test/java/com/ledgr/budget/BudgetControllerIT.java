package com.ledgr.budget;

import com.ledgr.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BudgetControllerIT extends BaseIntegrationTest {

    @Test
    void createReturnsBudgetWithCurrentSpend() throws Exception {
        String token = registerAndGetToken("Budget Create", "budget.create@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        spend(token, foodId, "80.00", "2026-03-10");

        mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"limitAmount":100.00,"month":3,"year":2026}
                                """.formatted(foodId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.categoryName").value("Alimentación"))
                .andExpect(jsonPath("$.currentSpend").value(80.00))
                .andExpect(jsonPath("$.percentage").value(80.0));
    }

    @Test
    void rejectsDuplicateBudgetForSamePeriod() throws Exception {
        String token = registerAndGetToken("Budget Dup", "budget.dup@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        createBudget(token, foodId, "100.00", 4, 2026);

        mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"limitAmount":200.00,"month":4,"year":2026}
                                """.formatted(foodId)))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsBudgetOnIncomeCategory() throws Exception {
        String token = registerAndGetToken("Budget Income", "budget.income@test.com");
        long salaryId = categoryIdByName(token, "Sueldo");

        mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"limitAmount":100.00,"month":3,"year":2026}
                                """.formatted(salaryId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listReturnsBudgetsOfRequestedMonthWithSpend() throws Exception {
        String token = registerAndGetToken("Budget List", "budget.list@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        long transportId = categoryIdByName(token, "Transporte");
        createBudget(token, foodId, "300.00", 5, 2026);
        createBudget(token, transportId, "100.00", 5, 2026);
        createBudget(token, foodId, "999.00", 6, 2026);
        spend(token, foodId, "150.00", "2026-05-10");
        spend(token, foodId, "60.00", "2026-05-20");
        spend(token, transportId, "120.00", "2026-05-12");

        mockMvc.perform(get("/api/budgets?month=5&year=2026").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].currentSpend").value(210.00))
                .andExpect(jsonPath("$[0].percentage").value(70.0))
                .andExpect(jsonPath("$[1].currentSpend").value(120.00))
                .andExpect(jsonPath("$[1].percentage").value(120.0));
    }

    @Test
    void updateChangesLimit() throws Exception {
        String token = registerAndGetToken("Budget Update", "budget.update@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        long id = createBudget(token, foodId, "100.00", 7, 2026);
        spend(token, foodId, "50.00", "2026-07-05");

        mockMvc.perform(put("/api/budgets/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"limitAmount":200.00,"month":7,"year":2026}
                                """.formatted(foodId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.limitAmount").value(200.00))
                .andExpect(jsonPath("$.currentSpend").value(50.00))
                .andExpect(jsonPath("$.percentage").value(25.0));
    }

    @Test
    void deleteRemovesBudget() throws Exception {
        String token = registerAndGetToken("Budget Delete", "budget.delete@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        long id = createBudget(token, foodId, "100.00", 8, 2026);

        mockMvc.perform(delete("/api/budgets/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/budgets?month=8&year=2026").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void cannotTouchAnotherUsersBudget() throws Exception {
        String ownerToken = registerAndGetToken("Budget Owner", "budget.owner@test.com");
        String intruderToken = registerAndGetToken("Budget Intruder", "budget.intruder@test.com");
        long foodId = categoryIdByName(ownerToken, "Alimentación");
        long id = createBudget(ownerToken, foodId, "100.00", 9, 2026);

        mockMvc.perform(delete("/api/budgets/" + id).header("Authorization", "Bearer " + intruderToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/budgets"))
                .andExpect(status().isUnauthorized());
    }

    private long createBudget(String token, long categoryId, String limit, int month, int year) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"limitAmount":%s,"month":%d,"year":%d}
                                """.formatted(categoryId, limit, month, year)))
                .andExpect(status().isCreated())
                .andReturn();
        return readBody(result).get("id").asLong();
    }

    private void spend(String token, long categoryId, String amount, String date) throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"amount":%s,"type":"EXPENSE","description":"gasto","date":"%s"}
                                """.formatted(categoryId, amount, date)))
                .andExpect(status().isCreated());
    }
}
