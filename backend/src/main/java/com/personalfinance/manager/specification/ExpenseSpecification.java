
package com.personalfinance.manager.specification;

import com.personalfinance.manager.entity.Expense;
import com.personalfinance.manager.entity.PaymentMethod;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseSpecification {

    // loc User ID
    public static Specification<Expense> hasUserId(Long userId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("user").get("id"),
                        userId
                );
    }

    // tim bang Description hoac Note
    public static Specification<Expense> hasKeyword(String keyword) {
        return (root, query, criteriaBuilder) -> {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("description")),
                            pattern
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("note")),
                            pattern
                    )
            );
        };
    }

    // loc Start Date
    public static Specification<Expense> hasStartDate(LocalDate startDate) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("expenseDate"),
                        startDate
                );
    }

    // loc End Date
    public static Specification<Expense> hasEndDate(LocalDate endDate) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("expenseDate"),
                        endDate
                );
    }

    // loc Category ID
    public static Specification<Expense> hasCategoryId(Long categoryId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("category").get("id"),
                        categoryId
                );
    }

    // loc  Payment Method
    public static Specification<Expense> hasPaymentMethod(
            PaymentMethod paymentMethod
    ) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("paymentMethod"),
                        paymentMethod
                );
    }

    // loc Minimum Amount
    public static Specification<Expense> hasMinAmount(BigDecimal minAmount) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("amount"),
                        minAmount
                );
    }

    // loc Maximum Amount
    public static Specification<Expense> hasMaxAmount(BigDecimal maxAmount) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("amount"),
                        maxAmount
                );
    }

    
}
