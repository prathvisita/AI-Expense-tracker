package com.prathviraj.expensetracker.service;

import com.prathviraj.expensetracker.ai.AiAssistant;
import com.prathviraj.expensetracker.dto.ExpenseRequest;
import com.prathviraj.expensetracker.dto.ExpenseResponse;
import com.prathviraj.expensetracker.dto.ParsedExpense;
import com.prathviraj.expensetracker.exception.BadInputException;
import com.prathviraj.expensetracker.exception.ExpenseNotFoundException;
import com.prathviraj.expensetracker.model.Expense;
import com.prathviraj.expensetracker.repository.ExpenseRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseService {

    private final ExpenseRepository repository;
    private final AiAssistant ai;
    private final Clock clock;

    public ExpenseService(ExpenseRepository repository, AiAssistant ai, Clock clock) {
        this.repository = repository;
        this.ai = ai;
        this.clock = clock;
    }

    @Transactional
    public ExpenseResponse create(ExpenseRequest request) {
        Expense saved = repository.save(new Expense(
                request.description(), request.amount(), request.category(), request.expenseDate()));
        return ExpenseResponse.from(saved);
    }

    /** The AI path: free text in, validated structured expense out, then saved like any other. */
    @Transactional
    public ExpenseResponse createFromText(String text) {
        ParsedExpense parsed = ai.parse(text, LocalDate.now(clock));
        Expense saved = repository.save(new Expense(
                parsed.description(), parsed.amount(), parsed.category(), parsed.date()));
        return ExpenseResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> list(LocalDate from, LocalDate to) {
        LocalDate end = to != null ? to : LocalDate.now(clock);
        LocalDate start = from != null ? from : end.minusDays(30);
        if (start.isAfter(end)) {
            throw new BadInputException("'from' must not be after 'to'");
        }
        return repository.findByExpenseDateBetweenOrderByExpenseDateDesc(start, end).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse get(Long id) {
        return ExpenseResponse.from(find(id));
    }

    @Transactional
    public ExpenseResponse update(Long id, ExpenseRequest request) {
        Expense expense = find(id);
        expense.setDescription(request.description());
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setExpenseDate(request.expenseDate());
        return ExpenseResponse.from(repository.save(expense));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Expense find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
    }
}
