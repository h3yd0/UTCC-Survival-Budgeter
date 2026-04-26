package com.budgeter.studentsurvivalbudgeter.controller;

import com.budgeter.studentsurvivalbudgeter.dto.ExpenseDto;
import com.budgeter.studentsurvivalbudgeter.dto.ExpenseRequest;
import com.budgeter.studentsurvivalbudgeter.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/budgets")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping("/{userId}/summary")
    public ResponseEntity<BudgetService.DailySurvivalSummary> getDailySummary(@PathVariable Long userId) {
        try {
            BudgetService.DailySurvivalSummary summary = budgetService.calculateDailySurvivalAllowance(userId);
            return ResponseEntity.ok(summary);

        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{userId}/expenses")
    public ResponseEntity<List<com.budgeter.studentsurvivalbudgeter.dto.ExpenseDto>> getExpenses(@PathVariable Long userId) {
        List<ExpenseDto> expenses = budgetService.getUserExpenses(userId);
        return ResponseEntity.ok(expenses);

    }    @PostMapping("/expense")
    public ResponseEntity<String> logExpense(@RequestBody ExpenseRequest request) {
        try {
            budgetService.logNewExpense(request);
            return ResponseEntity.ok("Expense logged successfully!");
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chatWithAi(@RequestBody Map<String, String> requestData) {
        String message = requestData.get("message");
        BigDecimal allowance = new BigDecimal(requestData.get("allowance"));
        String response = budgetService.chatWithSurvivalAssistant(allowance, message);
        return ResponseEntity.ok(Map.of("reply", response));
    }
}