package com.personalfinance.manager.service;

import com.personalfinance.manager.dto.CreateExpenseRequest;
import com.personalfinance.manager.dto.ExpenseResponse;
import com.personalfinance.manager.dto.UpdateExpenseRequest;
import com.personalfinance.manager.entity.*;
import com.personalfinance.manager.exception.InvalidCategoryException;
import com.personalfinance.manager.exception.InvalidExpenseFilterException;
import com.personalfinance.manager.exception.ResourceNotFoundException;
import com.personalfinance.manager.repository.CategoryRepository;
import com.personalfinance.manager.repository.ExpenseRepository;
import com.personalfinance.manager.specification.ExpenseSpecification;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            CategoryRepository categoryRepository
    ) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public ExpenseResponse createExpense(
            User user,
            CreateExpenseRequest request
    ) {

        // 1. tim category theo id
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        // 2. kiem tra category type
        if (category.getType() != CategoryType.EXPENSE) {
            throw new InvalidCategoryException(
                    "Selected category is not an expense category");
        }

        // 3. kiem tra category quyen so huu
        if (category.getUser() != null
                && !category.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Category not found");
        }

        // 4. tao expense entity
        Expense expense = new Expense(
                user,
                category,
                request.getAmount(),
                request.getDescription(),
                request.getExpenseDate(),
                request.getPaymentMethod(),
                request.getNote()
        );

        // 5. luu expense
        Expense savedExpense = expenseRepository.save(expense);

        // 6. chuyen entity thanh response DTO
        return new ExpenseResponse(
                savedExpense.getId(),
                savedExpense.getCategory().getId(),
                savedExpense.getCategory().getName(),
                savedExpense.getAmount(),
                savedExpense.getDescription(),
                savedExpense.getExpenseDate(),
                savedExpense.getPaymentMethod(),
                savedExpense.getNote(),
                savedExpense.getCreatedAt(),
                savedExpense.getUpdatedAt()
        );
    }

    private ExpenseResponse mapToResponse(Expense expense) {

        return new ExpenseResponse(
                expense.getId(),
                expense.getCategory().getId(),
                expense.getCategory().getName(),
                expense.getAmount(),
                expense.getDescription(),
                expense.getExpenseDate(),
                expense.getPaymentMethod(),
                expense.getNote(),
                expense.getCreatedAt(),
                expense.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(User user, Long expenseId) {

        // 1. Tim expense theo ID va User ID
       Expense expense = expenseRepository
               .findByIdAndUser_Id(expenseId, user.getId())
               .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));


        // 2. Chuyen entity thanh response DTO
        return mapToResponse(expense);
    }


    @Transactional
    public ExpenseResponse updateExpense(User user, Long expenseId, UpdateExpenseRequest request) {

        // 1. tim expense qua user da xac thuc
        Expense expense = expenseRepository
                .findByIdAndUser_Id(expenseId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        // 2. tim category
        Category category = categoryRepository
                .findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // 3. xac thuc category phai la EXPENSE va thuoc quyen so huu cua user
        if (category.getType() != CategoryType.EXPENSE ||
                (category.getUser() != null &&
                        !category.getUser().getId().equals(user.getId()))) {
            throw new InvalidCategoryException("Invalid expense category");
        }

        // 4. cap nhat expense
        expense.setCategory(category);
        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setPaymentMethod(request.getPaymentMethod());
        expense.setNote(request.getNote());

        // 5. luu vao db
        Expense updatedExpense = expenseRepository.save(expense);

        // 6. tra ket qua
        return mapToResponse(updatedExpense);
    }

    public void deleteExpense(User user, Long expenseId) {

        // 1. tim expense thong qua user da xac thuc
        Expense expense = expenseRepository
                .findByIdAndUser_Id(expenseId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        // 2. xoa expense
        expenseRepository.delete(expense);

    }


    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getExpenseHistory(
            User user,
            String keyword,
            LocalDate startDate,
            LocalDate endDate,
            Long categoryId,
            PaymentMethod paymentMethod,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            int page,
            int size
    ) {

        //--------------- VALIDATION--------------------

        if(page < 0) {
            throw new InvalidExpenseFilterException( "Page index must not be negative");
        }

        if(size <= 0) {
            throw new InvalidExpenseFilterException( "Size must be greater than or equal to 0");
        }

        if (size > 100) {
            throw new InvalidExpenseFilterException(
                    "Page size must not exceed 100");
        }

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            throw new InvalidExpenseFilterException(
                    "Start date must not be after end date");
        }


        if (minAmount != null && minAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidExpenseFilterException(
                    "Minimum amount must not be negative");
        }

        if (maxAmount != null && maxAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidExpenseFilterException(
                    "Maximum amount must not be negative");
        }

        if (minAmount != null && maxAmount != null
                && minAmount.compareTo(maxAmount) > 0) {
            throw new InvalidExpenseFilterException(
                    "Minimum amount must not be greater than maximum amount");
        }
        // --------------------------------------------------------

        // 1. Tao Specification bat dau voi dieu kien rong
        Specification<Expense> specification = (root, query, criteriaBuilder) ->
                criteriaBuilder.conjunction();


        // 2. Luon loc theo user id
        specification = specification.and(ExpenseSpecification.hasUserId(user.getId()));

        // 3. loc theo keyword
        if(keyword != null && !keyword.isBlank()) {
            specification = specification.and(ExpenseSpecification.hasKeyword(keyword));
        }

        // 4. loc theo start date
        if(startDate != null) {
            specification = specification.and(ExpenseSpecification.hasStartDate(startDate));
        }

        // 5. loc theo end date
        if(endDate != null) {
            specification = specification.and(ExpenseSpecification.hasEndDate(endDate));
        }

        // 6. loc theo category id
        if(categoryId != null) {
            specification = specification.and(ExpenseSpecification.hasCategoryId(categoryId));
        }

        // 7. loc theo payment method
        if(paymentMethod != null) {
            specification = specification.and(ExpenseSpecification.hasPaymentMethod(paymentMethod));
        }

        // 8. loc theo min amount
        if(minAmount != null) {
            specification = specification.and(ExpenseSpecification.hasMinAmount(minAmount));
        }

        // 9. loc theo max amount
        if(maxAmount != null) {
            specification = specification.and(ExpenseSpecification.hasMaxAmount(maxAmount));
        }

        // 10. tao pageable va sort expense moi nhat truoc
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("expenseDate"), Sort.Order.desc("createdAt")));

        // 11. truy van va chuyen Entity thanh Response DTO
        return expenseRepository.findAll(specification, pageable).map(this::mapToResponse);






    }
}