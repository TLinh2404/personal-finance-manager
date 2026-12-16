
package com.personalfinance.manager.dto;

import com.personalfinance.manager.entity.ReceivedMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class IncomeResponse {

    private Long id;
    private Long categoryId;
    private String categoryName;
    private BigDecimal amount;
    private String description;
    private LocalDate incomeDate;
    private ReceivedMethod receivedMethod;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public IncomeResponse(
            Long id,
            Long categoryId,
            String categoryName,
            BigDecimal amount,
            String description,
            LocalDate incomeDate,
            ReceivedMethod receivedMethod,
            String note,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.amount = amount;
        this.description = description;
        this.incomeDate = incomeDate;
        this.receivedMethod = receivedMethod;
        this.note = note;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getIncomeDate() {
        return incomeDate;
    }

    public ReceivedMethod getReceivedMethod() {
        return receivedMethod;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
