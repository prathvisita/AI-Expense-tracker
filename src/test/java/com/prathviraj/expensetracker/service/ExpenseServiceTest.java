package com.prathviraj.expensetracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prathviraj.expensetracker.ai.AiAssistant;
import com.prathviraj.expensetracker.dto.ExpenseResponse;
import com.prathviraj.expensetracker.dto.ParsedExpense;
import com.prathviraj.expensetracker.exception.BadInputException;
import com.prathviraj.expensetracker.exception.ExpenseNotFoundException;
import com.prathviraj.expensetracker.model.Category;
import com.prathviraj.expensetracker.model.Expense;
import com.prathviraj.expensetracker.repository.ExpenseRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository repository;
    @Mock
    private AiAssistant ai;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneOffset.UTC);
    private ExpenseService service;

    @BeforeEach
    void setUp() {
        service = new ExpenseService(repository, ai, clock);
    }

    @Test
    void createFromTextSavesTheParsedExpense() {
        LocalDate today = LocalDate.of(2026, 12, 13);
        when(ai.parse("Coffee 120", today))
                .thenReturn(new ParsedExpense("Coffee 120", new BigDecimal("120.00"), Category.FOOD, today));
        when(repository.save(any(Expense.class))).thenAnswer(call -> call.getArgument(0));

        ExpenseResponse response = service.createFromText("Coffee 120");

        assertEquals(Category.FOOD, response.category());
        assertEquals(new BigDecimal("120.00"), response.amount());
        verify(repository).save(any(Expense.class));
    }

    @Test
    void getThrowsWhenTheExpenseDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ExpenseNotFoundException.class, () -> service.get(99L));
    }

    @Test
    void listRejectsAReversedDateRange() {
        assertThrows(BadInputException.class,
                () -> service.list(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1)));
    }
}
