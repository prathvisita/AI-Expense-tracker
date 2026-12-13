package com.prathviraj.expensetracker.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.prathviraj.expensetracker.dto.ExpenseResponse;
import com.prathviraj.expensetracker.model.Category;
import com.prathviraj.expensetracker.service.ExpenseService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExpenseService service;

    @Test
    void invalidRequestReturns400WithFieldErrors() throws Exception {
        String body = "{\"description\":\"\",\"amount\":0,\"category\":\"FOOD\",\"expenseDate\":\"2026-12-01\"}";

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists())
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void validRequestReturns201() throws Exception {
        when(service.create(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new ExpenseResponse(1L, "Lunch", new BigDecimal("250.00"), Category.FOOD,
                        LocalDate.of(2026, 12, 1)));
        String body = "{\"description\":\"Lunch\",\"amount\":250,\"category\":\"FOOD\",\"expenseDate\":\"2026-12-01\"}";

        mockMvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.category").value("FOOD"));
    }
}
