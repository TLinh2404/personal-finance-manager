package com.personalfinance.manager.service;

import com.personalfinance.manager.dto.CreateIncomeRequest;
import com.personalfinance.manager.dto.IncomeResponse;
import com.personalfinance.manager.dto.UpdateIncomeRequest;
import com.personalfinance.manager.entity.*;
import com.personalfinance.manager.exception.InvalidCategoryException;
import com.personalfinance.manager.exception.ResourceNotFoundException;
import com.personalfinance.manager.repository.CategoryRepository;
import com.personalfinance.manager.repository.IncomeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final CategoryRepository categoryRepository;

    public IncomeService(IncomeRepository incomeRepository, CategoryRepository categoryRepository) {
        this.incomeRepository = incomeRepository;
        this.categoryRepository = categoryRepository;
    }


    @Transactional
    public IncomeResponse createIncome(User user, CreateIncomeRequest request) {

        // 1. tim category bang id
        Category category = categoryRepository
                .findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found!"));

        // 2. kiem tra category type
        if(category.getType() != CategoryType.INCOME) {
            throw new InvalidCategoryException( "Selected category is not an income category");
        }

        // 3. kiem tra quyen so huu category
        if(category.getUser() != null && !category.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Category not found!");
        }

        // 4. tao income entity
        Income income = new Income(
                user,
                category,
                request.getAmount(),
                request.getDescription(),
                request.getIncomeDate(),
                request.getReceivedMethod(),
                request.getNote()
        );

        // 5, luu income
        Income  savedIncome = incomeRepository.save(income);

        // 6, chuyen entity thanh dto
        return new IncomeResponse(
                savedIncome.getId(),
                savedIncome.getCategory().getId(),
                savedIncome.getCategory().getName(),
                savedIncome.getAmount(),
                savedIncome.getDescription(),
                savedIncome.getIncomeDate(),
                savedIncome.getReceivedMethod(),
                savedIncome.getNote(),
                savedIncome.getCreatedAt(),
                savedIncome.getUpdatedAt()
        );

    }
    
    private IncomeResponse mapToResponse(Income income) {
        return new IncomeResponse(
                income.getId(),
                income.getCategory().getId(),
                income.getCategory().getName(),
                income.getAmount(),
                income.getDescription(),
                income.getIncomeDate(),
                income.getReceivedMethod(),
                income.getNote(),
                income.getCreatedAt(),
                income.getUpdatedAt()
        );

    }

    @Transactional(readOnly = true)
    public IncomeResponse getIncomeById(Long incomeId, User user) {

        // 1. tim income theo id va user
        Income income = incomeRepository
                .findByIdAndUser_Id(incomeId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Income not found"));

        // 2. chuyen entity thanh response DTO
        return mapToResponse(income);

    }

    @Transactional
    public IncomeResponse updateIncome(User user, Long incomeId, UpdateIncomeRequest request) {

        // 1, tim income qua user da xac thuc
        Income income = incomeRepository
                .findByIdAndUser_Id(incomeId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Income not found"));

        // 2. tim category
        Category category = categoryRepository
                .findById(request.getCategoryId())
                .orElseThrow(()  -> new ResourceNotFoundException("Category not found"));

        // 3, xac thuc category type phai la INCOME va thuoc quyen so huu cua user
        if (category.getType() != CategoryType.INCOME ||
                (category.getUser()!= null &&
                        !category.getUser().getId().equals(user.getId()))) {
            throw new InvalidCategoryException( "Invalid income category");
        }

        // 4. cap nhat income
        income.setCategory(category);
        income.setAmount(request.getAmount());
        income.setDescription(request.getDescription());
        income.setIncomeDate(request.getIncomeDate());
        income.setReceivedMethod(request.getReceivedMethod());
        income.setNote(request.getNote());

        // 5. luu vao db
        Income updatedIncome = incomeRepository.save(income);

        // 6. tra ket qua
        return mapToResponse(updatedIncome);
    }

    @Transactional
    public void deleteIncome(User user, Long incomeId) {

        // 1. tim income qua user da xac thuc
        Income income = incomeRepository
                .findByIdAndUser_Id(incomeId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Income not found"));

        // 2. xoa income
        incomeRepository.delete(income);


    }

}
