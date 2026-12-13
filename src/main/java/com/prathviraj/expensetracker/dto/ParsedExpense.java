package com.prathviraj.expensetracker.dto;

import com.prathviraj.expensetracker.model.Category;
import java.math.BigDecimal;
import java.time.LocalDate;

/** The validated result of turning free text into a structured expense. */
public record ParsedExpense(String description, BigDecimal amount, Category category, LocalDate date) {
}
