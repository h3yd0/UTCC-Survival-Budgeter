package com.budgeter.studentsurvivalbudgeter.dto;

import com.budgeter.studentsurvivalbudgeter.entity.Expense;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public record ExpenseDto(
        BigDecimal amount,
        String description,
        String formattedDate
) {
    public static ExpenseDto fromEntity(Expense expense) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM, yyyy");
        return new ExpenseDto(
                expense.getAmount(),
                expense.getDescription(),
                expense.getExpenseDate().format(formatter)
        );
    }
}