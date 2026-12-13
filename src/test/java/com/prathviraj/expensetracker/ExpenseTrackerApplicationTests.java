package com.prathviraj.expensetracker;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** End-to-end smoke test with the rule-based provider and in-memory H2 (no API key needed). */
@SpringBootTest
@AutoConfigureMockMvc
class ExpenseTrackerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void naturalLanguageExpenseIsSavedAndListed() throws Exception {
        mockMvc.perform(post("/api/expenses/natural-language")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Spent 450 on Swiggy dinner\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").value("FOOD"))
                .andExpect(jsonPath("$.amount").value(450.0));

        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("FOOD"));
    }

    @Test
    void insightsEndpointReturnsASummary() throws Exception {
        mockMvc.perform(get("/api/insights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").exists());
    }
}
