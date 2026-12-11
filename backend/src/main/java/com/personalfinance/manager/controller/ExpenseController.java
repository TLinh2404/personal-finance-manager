package com.personalfinance.manager.controller;

import com.personalfinance.manager.dto.CreateExpenseRequest;
import com.personalfinance.manager.dto.ExpenseResponse;
import com.personalfinance.manager.dto.UpdateExpenseRequest;
import com.personalfinance.manager.entity.User;
import com.personalfinance.manager.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.function.EntityResponse;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateExpenseRequest request
    ) {

        ExpenseResponse response = expenseService.createExpense(user, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> getExpense(
            @AuthenticationPrincipal User user,
            @PathVariable Long expenseId) {

        return ResponseEntity.ok(
                expenseService.getExpenseById(user, expenseId)
        );
    }

    @PutMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @AuthenticationPrincipal User user,
            @PathVariable Long expenseId,
            @Valid @RequestBody UpdateExpenseRequest request) {

        return ResponseEntity.ok(
                expenseService.updateExpense(user, expenseId, request)
        );
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> deleteExpense(
            @AuthenticationPrincipal User user,
            @PathVariable Long expenseId
    ) {
        expenseService.deleteExpense(user, expenseId);

        return ResponseEntity.noContent().build();
    }

}