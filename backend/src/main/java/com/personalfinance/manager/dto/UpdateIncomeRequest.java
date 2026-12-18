
package com.personalfinance.manager.dto;

import com.personalfinance.manager.entity.ReceivedMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class UpdateIncomeRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "Amount must be greater than 0")
    @Digits(integer = 17, fraction = 2,
            message = "Amount must have at most 2 decimal places")
    private BigDecimal amount;

    @NotBlank(message = "Description is required")
    @Size(max = 150, message = "Description must not exceed 150 characters")
    private String description;

    @NotNull(message = "Income date is required")
    private LocalDate incomeDate;

    @NotNull(message = "Received method is required")
    private ReceivedMethod receivedMethod;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @Size(max = 500, message = "Note must not exceed 500 characters")
    private String note;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public LocalDate getIncomeDate() {
        return incomeDate;
    }

    public void setIncomeDate(LocalDate incomeDate) {
        this.incomeDate = incomeDate;
    }

    public ReceivedMethod getReceivedMethod() {
        return receivedMethod;
    }

    public void setReceivedMethod(ReceivedMethod receivedMethod) {
        this.receivedMethod = receivedMethod;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
