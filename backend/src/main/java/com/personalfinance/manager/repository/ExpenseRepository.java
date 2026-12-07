package com.personalfinance.manager.repository;

import com.personalfinance.manager.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    //Tìm một khoản chi theo cả Expense ID và User ID
    Optional<Expense> findByIdAndUser_Id(Long id, Long userId);

    //Lấy tất cả khoản chi thuộc một User
    List<Expense> findAllByUser_Id(Long userId);

}
