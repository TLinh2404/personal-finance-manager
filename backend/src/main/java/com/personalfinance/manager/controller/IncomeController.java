
package com.personalfinance.manager.controller;

import com.personalfinance.manager.dto.CreateIncomeRequest;
import com.personalfinance.manager.dto.IncomeResponse;
import com.personalfinance.manager.entity.User;
import com.personalfinance.manager.service.IncomeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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
}
