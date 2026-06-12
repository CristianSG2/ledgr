package com.ledgr.transaction;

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

class TransactionControllerIT extends BaseIntegrationTest {

    @Test
    void createReturnsTransactionWithCategoryDetails() throws Exception {
        String token = registerAndGetToken("Tx Create", "tx.create@test.com");
        long foodId = categoryIdByName(token, "Alimentación");

        mockMvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"amount":42.50,"type":"EXPENSE","description":"Supermercado","date":"2026-03-10"}
                                """.formatted(foodId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.amount").value(42.50))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.categoryName").value("Alimentación"))
                .andExpect(jsonPath("$.date").value("2026-03-10"));
    }

    @Test
    void createValidatesBody() throws Exception {
        String token = registerAndGetToken("Tx Invalid", "tx.invalid@test.com");
        mockMvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":null,"amount":-5,"type":"EXPENSE","date":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.categoryId").exists())
                .andExpect(jsonPath("$.errors.amount").exists())
                .andExpect(jsonPath("$.errors.date").exists());
    }

    @Test
    void listFiltersByMonthCategoryAndType() throws Exception {
        String token = registerAndGetToken("Tx Filter", "tx.filter@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        long transportId = categoryIdByName(token, "Transporte");
        long salaryId = categoryIdByName(token, "Sueldo");

        createTransaction(token, foodId, "100.00", "EXPENSE", "Compra marzo", "2026-03-05");
        createTransaction(token, transportId, "30.00", "EXPENSE", "Metro marzo", "2026-03-08");
        createTransaction(token, salaryId, "2000.00", "INCOME", "Nómina marzo", "2026-03-01");
        createTransaction(token, foodId, "55.00", "EXPENSE", "Compra abril", "2026-04-02");

        // month filter
        mockMvc.perform(get("/api/transactions?month=3&year=2026").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // category filter
        mockMvc.perform(get("/api/transactions?month=3&year=2026&categoryId=" + foodId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("Compra marzo"));

        // type filter
        mockMvc.perform(get("/api/transactions?month=3&year=2026&type=INCOME")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("INCOME"));

        // other month
        mockMvc.perform(get("/api/transactions?month=4&year=2026").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("Compra abril"));
    }

    @Test
    void listIsOrderedByDateDescending() throws Exception {
        String token = registerAndGetToken("Tx Order", "tx.order@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        createTransaction(token, foodId, "10.00", "EXPENSE", "Primera", "2026-05-01");
        createTransaction(token, foodId, "20.00", "EXPENSE", "Última", "2026-05-20");

        mockMvc.perform(get("/api/transactions?month=5&year=2026").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Última"))
                .andExpect(jsonPath("$[1].description").value("Primera"));
    }

    @Test
    void updateModifiesOwnTransaction() throws Exception {
        String token = registerAndGetToken("Tx Update", "tx.update@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        long ocioId = categoryIdByName(token, "Ocio");
        long id = createTransaction(token, foodId, "15.00", "EXPENSE", "Original", "2026-03-15");

        mockMvc.perform(put("/api/transactions/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"amount":99.99,"type":"EXPENSE","description":"Editada","date":"2026-03-16"}
                                """.formatted(ocioId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(99.99))
                .andExpect(jsonPath("$.description").value("Editada"))
                .andExpect(jsonPath("$.categoryName").value("Ocio"));
    }

    @Test
    void deleteRemovesOwnTransaction() throws Exception {
        String token = registerAndGetToken("Tx Delete", "tx.delete@test.com");
        long foodId = categoryIdByName(token, "Alimentación");
        long id = createTransaction(token, foodId, "12.00", "EXPENSE", "Para borrar", "2026-03-20");

        mockMvc.perform(delete("/api/transactions/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/transactions?month=3&year=2026").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void cannotTouchAnotherUsersTransaction() throws Exception {
        String ownerToken = registerAndGetToken("Tx Owner", "tx.owner@test.com");
        String intruderToken = registerAndGetToken("Tx Intruder", "tx.intruder@test.com");
        long foodId = categoryIdByName(ownerToken, "Alimentación");
        long id = createTransaction(ownerToken, foodId, "33.00", "EXPENSE", "Privada", "2026-03-25");

        mockMvc.perform(put("/api/transactions/" + id)
                        .header("Authorization", "Bearer " + intruderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"amount":1.00,"type":"EXPENSE","description":"hack","date":"2026-03-25"}
                                """.formatted(foodId)))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/transactions/" + id).header("Authorization", "Bearer " + intruderToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isUnauthorized());
    }

    private long createTransaction(String token, long categoryId, String amount, String type, String description,
                                   String date) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":%d,"amount":%s,"type":"%s","description":"%s","date":"%s"}
                                """.formatted(categoryId, amount, type, description, date)))
                .andExpect(status().isCreated())
                .andReturn();
        return readBody(result).get("id").asLong();
    }
}
