package com.personalfinance.manager.service;

import com.personalfinance.manager.dto.CreateExpenseRequest;
import com.personalfinance.manager.dto.ExpenseResponse;
import com.personalfinance.manager.dto.UpdateExpenseRequest;
import com.personalfinance.manager.entity.Category;
import com.personalfinance.manager.entity.CategoryType;
import com.personalfinance.manager.entity.Expense;
import com.personalfinance.manager.entity.User;
import com.personalfinance.manager.exception.InvalidCategoryException;
import com.personalfinance.manager.exception.ResourceNotFoundException;
import com.personalfinance.manager.repository.CategoryRepository;
import com.personalfinance.manager.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}