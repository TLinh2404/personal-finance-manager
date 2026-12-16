
package com.personalfinance.manager.repository;

import com.personalfinance.manager.entity.Income;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncomeRepository extends JpaRepository<Income, Long> {
}
