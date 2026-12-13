package com.prathviraj.expensetracker.web;

import com.prathviraj.expensetracker.dto.InsightsResponse;
import com.prathviraj.expensetracker.service.InsightService;
import java.time.YearMonth;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/insights")
public class InsightsController {

    private final InsightService service;

    public InsightsController(InsightService service) {
        this.service = service;
    }

    /** Example: GET /api/insights?month=2026-12 (defaults to the current month). */
    @GetMapping
    public InsightsResponse insights(@RequestParam(required = false)
                                     @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return service.forMonth(month);
    }
}
