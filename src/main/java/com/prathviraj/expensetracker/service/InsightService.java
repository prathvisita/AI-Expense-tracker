package com.prathviraj.expensetracker.service;

import com.prathviraj.expensetracker.ai.AiAssistant;
import com.prathviraj.expensetracker.dto.CategoryTotal;
import com.prathviraj.expensetracker.dto.InsightsResponse;
import com.prathviraj.expensetracker.repository.ExpenseRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InsightService {

    private final ExpenseRepository repository;
    private final AiAssistant ai;
    private final Clock clock;

    public InsightService(ExpenseRepository repository, AiAssistant ai, Clock clock) {
        this.repository = repository;
        this.ai = ai;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public InsightsResponse forMonth(YearMonth requested) {
        YearMonth month = requested != null ? requested : YearMonth.now(clock);
        List<CategoryTotal> totals = repository.totalsByCategory(month.atDay(1), month.atEndOfMonth());
        BigDecimal total = totals.stream().map(CategoryTotal::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        String summary = ai.summarize(month.toString(), totals, total);
        return new InsightsResponse(month.toString(), total, totals, summary);
    }
}
