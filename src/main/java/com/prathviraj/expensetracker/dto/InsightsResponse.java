package com.prathviraj.expensetracker.dto;

import java.math.BigDecimal;
import java.util.List;

public record InsightsResponse(String month, BigDecimal total, List<CategoryTotal> byCategory, String summary) {
}
