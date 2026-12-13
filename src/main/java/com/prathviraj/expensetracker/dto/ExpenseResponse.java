package com.prathviraj.expensetracker.dto;

import com.prathviraj.expensetracker.model.Category;
import com.prathviraj.expensetracker.model.Expense;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(Long id, String description, BigDecimal amount, Category category, LocalDate expenseDate) {

    public static ExpenseResponse from(Expense e) {
        return new ExpenseResponse(e.getId(), e.getDescription(), e.getAmount(), e.getCategory(), e.getExpenseDate());
    }
}
