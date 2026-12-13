package com.prathviraj.expensetracker.ai;

import com.prathviraj.expensetracker.dto.CategoryTotal;
import com.prathviraj.expensetracker.dto.ParsedExpense;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * The one interface the rest of the app depends on. Each provider (rule-based, Anthropic, ...)
 * is an adapter behind it, chosen with the ai.provider property.
 */
public interface AiAssistant {

    /** Turns free text such as "Spent 450 on Swiggy dinner yesterday" into a validated expense. */
    ParsedExpense parse(String text, LocalDate today);

    /** Writes a short plain-language summary of one month of spending. */
    String summarize(String month, List<CategoryTotal> totals, BigDecimal total);
}
