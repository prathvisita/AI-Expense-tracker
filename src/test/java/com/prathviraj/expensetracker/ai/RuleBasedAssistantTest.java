package com.prathviraj.expensetracker.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.prathviraj.expensetracker.dto.CategoryTotal;
import com.prathviraj.expensetracker.dto.ParsedExpense;
import com.prathviraj.expensetracker.exception.BadInputException;
import com.prathviraj.expensetracker.model.Category;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class RuleBasedAssistantTest {

    private final RuleBasedAssistant assistant = new RuleBasedAssistant();
    private final LocalDate today = LocalDate.of(2026, 12, 13);

    @Test
    void parsesAmountCategoryAndYesterday() {
        ParsedExpense parsed = assistant.parse("Spent 450 on Swiggy dinner yesterday", today);

        assertEquals(new BigDecimal("450.00"), parsed.amount());
        assertEquals(Category.FOOD, parsed.category());
        assertEquals(today.minusDays(1), parsed.date());
    }

    @Test
    void handlesCurrencySymbolAndThousandsSeparator() {
        ParsedExpense parsed = assistant.parse("Paid \u20B91,200 for electricity bill", today);

        assertEquals(new BigDecimal("1200.00"), parsed.amount());
        assertEquals(Category.BILLS, parsed.category());
        assertEquals(today, parsed.date());
    }

    @Test
    void unknownWordsFallBackToOther() {
        ParsedExpense parsed = assistant.parse("Gave 300 to a friend", today);

        assertEquals(Category.OTHER, parsed.category());
    }

    @Test
    void rejectsTextWithoutAmount() {
        assertThrows(BadInputException.class, () -> assistant.parse("Bought something nice", today));
    }

    @Test
    void summaryNamesTheBiggestCategory() {
        List<CategoryTotal> totals = List.of(
                new CategoryTotal(Category.FOOD, new BigDecimal("300.00")),
                new CategoryTotal(Category.BILLS, new BigDecimal("100.00")));

        String summary = assistant.summarize("2026-12", totals, new BigDecimal("400.00"));

        assertTrue(summary.contains("Food"));
        assertTrue(summary.contains("75%"));
    }

    @Test
    void summaryHandlesAMonthWithNoExpenses() {
        assertEquals("No expenses recorded for 2026-11.",
                assistant.summarize("2026-11", List.of(), BigDecimal.ZERO));
    }
}
