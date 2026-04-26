package com.budgeter.studentsurvivalbudgeter.service;

import com.budgeter.studentsurvivalbudgeter.dto.ExpenseRequest;
import com.budgeter.studentsurvivalbudgeter.entity.BudgetCycle;
import com.budgeter.studentsurvivalbudgeter.entity.Expense;
import com.budgeter.studentsurvivalbudgeter.repository.BudgetCycleRepository;
import com.budgeter.studentsurvivalbudgeter.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetCycleRepository budgetCycleRepository;
    private final ExpenseRepository expenseRepository;
    private final AiService aiService;

    public record DailySurvivalSummary(
            BigDecimal totalBudget,
            BigDecimal totalSpent,
            BigDecimal remainingTotal,
            long daysRemaining,
            BigDecimal dailyAllowance,
            String aiAdvice
    ) {}

    public DailySurvivalSummary calculateDailySurvivalAllowance(Long userId) {

        BudgetCycle activeCycle = budgetCycleRepository.findByUserIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new RuntimeException("No active budget cycle found for this user."));

        List<Expense> cycleExpenses = expenseRepository.findByBudgetCycleId(activeCycle.getId());

        BigDecimal totalSpent = cycleExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remainingTotal = activeCycle.getTotalBudget().subtract(totalSpent);

        long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), activeCycle.getEndDate());

        if (daysRemaining <= 0) {
            daysRemaining = 1;
        }

        BigDecimal dailyAllowance = remainingTotal.divide(BigDecimal.valueOf(daysRemaining), 2, RoundingMode.HALF_UP);

        String expenseHistory = cycleExpenses.stream()
                .limit(5)
                .map(e -> (e.getDescription() != null ? e.getDescription() : "ไม่ระบุ") + " (" + e.getAmount() + "B)")
                .collect(Collectors.joining(", "));

        if (expenseHistory.isEmpty()) {
            expenseHistory = "ยังไม่มีประวัติการใช้จ่าย";
        }

        LocalDate today = LocalDate.now();
        String advice;

        if (today.equals(activeCycle.getLastAdviceDate()) && activeCycle.getDailyAiAdvice() != null) {

            advice = activeCycle.getDailyAiAdvice();
            System.out.println("Using cached AI advice to bypass Google API!");

        } else {

            System.out.println("Fetching fresh AI advice from Google...");
            advice = aiService.getSurvivalAdvice(dailyAllowance, expenseHistory);

            activeCycle.setDailyAiAdvice(advice);
            activeCycle.setLastAdviceDate(today);
            budgetCycleRepository.save(activeCycle);
        }

        return new DailySurvivalSummary(
                activeCycle.getTotalBudget(),
                totalSpent,
                remainingTotal,
                daysRemaining,
                dailyAllowance,
                advice
        );
    }

    public void logNewExpense(ExpenseRequest request) {
        BudgetCycle activeCycle = budgetCycleRepository.findByUserIdAndIsActiveTrue(request.userId())
                .orElseThrow(() -> new RuntimeException("Cannot log expense: No active budget cycle found."));

        Expense newExpense = new Expense();
        newExpense.setBudgetCycle(activeCycle);
        newExpense.setAmount(request.amount());
        newExpense.setCategory(request.category());
        newExpense.setDescription(request.description());

        expenseRepository.save(newExpense);
    }

    public List<com.budgeter.studentsurvivalbudgeter.dto.ExpenseDto> getUserExpenses(Long userId) {

        BudgetCycle activeCycle = budgetCycleRepository.findByUserIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new RuntimeException("No active budget cycle found."));

        List<Expense> expenses = expenseRepository.findByBudgetCycleIdOrderByExpenseDateDesc(activeCycle.getId());

        return expenses.stream()
                .map(com.budgeter.studentsurvivalbudgeter.dto.ExpenseDto::fromEntity)
                .toList();
    }

    public String chatWithSurvivalAssistant(BigDecimal allowance, String message) {
        return aiService.chatWithAi(allowance, message);
    }
}