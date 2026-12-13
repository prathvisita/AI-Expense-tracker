package com.prathviraj.expensetracker.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.prathviraj.expensetracker.dto.ParsedExpense;
import com.prathviraj.expensetracker.exception.AiOutputException;
import com.prathviraj.expensetracker.model.Category;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Tests the validation of model output only, so no network or API key is needed. */
class AnthropicAssistantTest {

    private final LocalDate today = LocalDate.of(2026, 12, 13);

    @Test
    void acceptsValidJson() {
        ParsedExpense parsed = AnthropicAssistant.fromJson(
                "{\"description\":\"Dinner\",\"amount\":450,\"category\":\"FOOD\",\"date\":\"2026-12-12\"}", today);

        assertEquals("Dinner", parsed.description());
        assertEquals(new BigDecimal("450.00"), parsed.amount());
        assertEquals(Category.FOOD, parsed.category());
        assertEquals(LocalDate.of(2026, 12, 12), parsed.date());
    }

    @Test
    void extractsJsonFromCodeFencesAndExtraProse() {
        String raw = "Here you go:\n```json\n{\"description\":\"Cab\",\"amount\":\"120.5\","
                + "\"category\":\"transport\",\"date\":\"\"}\n```";

        ParsedExpense parsed = AnthropicAssistant.fromJson(raw, today);

        assertEquals(new BigDecimal("120.50"), parsed.amount());
        assertEquals(Category.TRANSPORT, parsed.category());
        assertEquals(today, parsed.date());
    }

    @Test
    void unknownCategoryBecomesOther() {
        ParsedExpense parsed = AnthropicAssistant.fromJson(
                "{\"description\":\"Pet\",\"amount\":99,\"category\":\"PETS\"}", today);

        assertEquals(Category.OTHER, parsed.category());
    }

    @Test
    void rejectsNegativeAmount() {
        assertThrows(AiOutputException.class, () -> AnthropicAssistant.fromJson(
                "{\"description\":\"x\",\"amount\":-5,\"category\":\"FOOD\"}", today));
    }

    @Test
    void rejectsFutureDate() {
        assertThrows(AiOutputException.class, () -> AnthropicAssistant.fromJson(
                "{\"description\":\"x\",\"amount\":5,\"category\":\"FOOD\",\"date\":\"2027-01-01\"}", today));
    }

    @Test
    void rejectsNonJson() {
        assertThrows(AiOutputException.class, () -> AnthropicAssistant.fromJson("Sorry, I cannot help.", today));
    }
}
