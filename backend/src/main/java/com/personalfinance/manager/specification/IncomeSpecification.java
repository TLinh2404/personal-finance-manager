package com.personalfinance.manager.specification;

import com.personalfinance.manager.entity.Income;
import com.personalfinance.manager.entity.ReceivedMethod;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class IncomeSpecification {

    // loc User id
    public static Specification<Income> hasUserId(Long userId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("user").get("id"), userId
                );
    }

    // loc bang description hoac la note
    public static Specification<Income> hasKeyword(String keyword) {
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

    // loc bang StartDate
    public static Specification<Income> hasStartDate(LocalDate startDate) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("incomeDate"),
                        startDate
                );
    }

    // loc bang EndDate
    public static Specification<Income> hasEndDate(LocalDate endDate) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("incomeDate"),
                        endDate
                );
    }

    // loc bang Category ID
    public static Specification<Income> hasCategoryId(Long categoryId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("category").get("id"),
                        categoryId
                );
    }

    // loc bang Received method
    public static Specification<Income> hasReceivedMethod(ReceivedMethod receivedMethod) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("receivedMethod"),
                        receivedMethod
                );
    }

    // loc bang Minimum Amount
    public static Specification<Income> hasMinAmount(BigDecimal minAmount) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("amount"),
                        minAmount
                );
    }

    // loc bang Maximum Amount
    public static Specification<Income> hasMaxAmount(BigDecimal maxAmount) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("amount"),
                        maxAmount
                );
    }


}
