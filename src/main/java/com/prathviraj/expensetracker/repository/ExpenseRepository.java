package com.prathviraj.expensetracker.repository;

import com.prathviraj.expensetracker.dto.CategoryTotal;
import com.prathviraj.expensetracker.model.Expense;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByExpenseDateBetweenOrderByExpenseDateDesc(LocalDate from, LocalDate to);

    @Query("select new com.prathviraj.expensetracker.dto.CategoryTotal(e.category, sum(e.amount)) "
            + "from Expense e where e.expenseDate between :from and :to "
            + "group by e.category order by sum(e.amount) desc")
    List<CategoryTotal> totalsByCategory(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
