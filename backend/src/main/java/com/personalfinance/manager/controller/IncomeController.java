
package com.personalfinance.manager.controller;

import com.personalfinance.manager.dto.*;
import com.personalfinance.manager.entity.PaymentMethod;
import com.personalfinance.manager.entity.ReceivedMethod;
import com.personalfinance.manager.entity.User;
import com.personalfinance.manager.service.IncomeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/incomes")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @PostMapping
    public ResponseEntity<IncomeResponse> createIncome(
            @Valid @RequestBody CreateIncomeRequest request,
            @AuthenticationPrincipal User user) {

        IncomeResponse response = incomeService.createIncome(user, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{incomeId}")
    public ResponseEntity<IncomeResponse> getIncomeById(@PathVariable Long incomeId, @AuthenticationPrincipal User user) {

        IncomeResponse response = incomeService.getIncomeById(incomeId, user);

        return ResponseEntity.ok(response);

    }

    @PutMapping("/{incomeId}")
    public ResponseEntity<IncomeResponse> updateIncome(
            @AuthenticationPrincipal User user,
            @PathVariable Long incomeId,
            @Valid @RequestBody UpdateIncomeRequest request) {

        return ResponseEntity.ok(
                incomeService.updateIncome(user, incomeId, request)
        );
    }

    @DeleteMapping("/{incomeId}")
    public ResponseEntity<Void> deleteIncome(
            @AuthenticationPrincipal User user,
            @PathVariable Long incomeId
    ) {
        incomeService.deleteIncome(user, incomeId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<IncomeResponse>> getIncomeHistory(
            @AuthenticationPrincipal User user,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,

            @RequestParam(required = false) String keyword,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @RequestParam(required = false) Long categoryId,

            @RequestParam(required = false) ReceivedMethod receivedMethod,

            @RequestParam(required = false) BigDecimal minAmount,

            @RequestParam(required = false) BigDecimal maxAmount
    ) {

        Page<IncomeResponse> response = incomeService.getIncomeHistory(
                user,
                keyword,
                startDate,
                endDate,
                categoryId,
                receivedMethod,
                minAmount,
                maxAmount,
                page,
                size
        );

        return ResponseEntity.ok(response);
    }
}
