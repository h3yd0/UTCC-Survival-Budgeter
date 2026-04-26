package com.budgeter.studentsurvivalbudgeter.dto;

import java.math.BigDecimal;

public record ExpenseRequest(
        Long userId,
        BigDecimal amount,
        String category,
        String description
) {}