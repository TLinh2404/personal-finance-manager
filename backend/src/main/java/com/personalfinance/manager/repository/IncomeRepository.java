
package com.personalfinance.manager.repository;

import com.personalfinance.manager.entity.Income;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IncomeRepository extends JpaRepository<Income, Long> {

    Optional<Income> findByIdAndUser_Id(Long id,  Long userId);

}
