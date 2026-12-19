package com.personalfinance.manager.service;

import com.personalfinance.manager.dto.CreateIncomeRequest;
import com.personalfinance.manager.dto.IncomeResponse;
import com.personalfinance.manager.dto.UpdateIncomeRequest;
import com.personalfinance.manager.entity.*;
import com.personalfinance.manager.exception.InvalidCategoryException;
import com.personalfinance.manager.exception.InvalidIncomeFilterException;
import com.personalfinance.manager.exception.ResourceNotFoundException;
import com.personalfinance.manager.repository.CategoryRepository;
import com.personalfinance.manager.repository.IncomeRepository;
import com.personalfinance.manager.specification.IncomeSpecification;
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


    @Transactional(readOnly = true)
    public Page<IncomeResponse> getIncomeHistory(
            User user,
            String keyword,
            LocalDate startDate,
            LocalDate endDate,
            Long categoryId,
            ReceivedMethod receivedMethod,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            int page,
            int size
    ) {

        // VALIDATION

        if (page < 0) {
            throw new InvalidIncomeFilterException(
                    "Page index must not be negative");
        }

        if (size <= 0) {
            throw new InvalidIncomeFilterException(
                    "Size must be greater than 0");
        }

        if (size > 100) {
            throw new InvalidIncomeFilterException(
                    "Page size must not exceed 100");
        }

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            throw new InvalidIncomeFilterException(
                    "Start date must not be after end date");
        }

        if (minAmount != null
                && minAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidIncomeFilterException(
                    "Minimum amount must not be negative");
        }

        if (maxAmount != null
                && maxAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidIncomeFilterException(
                    "Maximum amount must not be negative");
        }

        if (minAmount != null && maxAmount != null
                && minAmount.compareTo(maxAmount) > 0) {
            throw new InvalidIncomeFilterException(
                    "Minimum amount must not be greater than maximum amount");
        }
        // --------------------------------------------------------

        // 1. Tao Specification bat dau voi dieu kien rong

        Specification<Income> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.conjunction();

        // 2. Luon loc theo user id
        specification = specification.and(
                IncomeSpecification.hasUserId(user.getId()));

        // 3. loc theo keyword
        if (keyword != null && !keyword.isBlank()) {
            specification = specification.and(
                    IncomeSpecification.hasKeyword(keyword));
        }

        // 4. loc theo start date
        if (startDate != null) {
            specification = specification.and(
                    IncomeSpecification.hasStartDate(startDate));
        }

        // 5. loc theo end date
        if (endDate != null) {
            specification = specification.and(
                    IncomeSpecification.hasEndDate(endDate));
        }

        // 6. loc theo category id
        if (categoryId != null) {
            specification = specification.and(
                    IncomeSpecification.hasCategoryId(categoryId));
        }

        // 7. loc theo payment method
        if (receivedMethod != null) {
            specification = specification.and(
                    IncomeSpecification.hasReceivedMethod(receivedMethod));
        }

        // 8. loc theo min amount
        if (minAmount != null) {
            specification = specification.and(
                    IncomeSpecification.hasMinAmount(minAmount));
        }

        // 9. loc theo max amount
        if (maxAmount != null) {
            specification = specification.and(
                    IncomeSpecification.hasMaxAmount(maxAmount));
        }

        // 10. tao pageable va sort income moi nhat truoc
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("incomeDate"),
                        Sort.Order.desc("createdAt")
                )
        );

        // 11. truy van va chuyen Entity thanh Response DTO
        return incomeRepository
                .findAll(specification, pageable)
                .map(this::mapToResponse);
    }

}
