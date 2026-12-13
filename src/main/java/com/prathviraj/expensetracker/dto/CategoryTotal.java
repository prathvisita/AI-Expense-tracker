package com.prathviraj.expensetracker.dto;

import com.prathviraj.expensetracker.model.Category;
import java.math.BigDecimal;

public record CategoryTotal(Category category, BigDecimal total) {
}
