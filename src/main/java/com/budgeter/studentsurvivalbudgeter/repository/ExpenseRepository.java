package com.budgeter.studentsurvivalbudgeter.repository;

import com.budgeter.studentsurvivalbudgeter.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByBudgetCycleId(Long budgetCycleId);
    List<Expense> findByBudgetCycleIdOrderByExpenseDateDesc(Long budgetCycleId);
}