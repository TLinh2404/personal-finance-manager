package com.personalfinance.manager.repository;

import com.personalfinance.manager.entity.Category;
import com.personalfinance.manager.entity.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    //tim danh muc mac dinh theo loai
    List<Category> findByTypeAndUserIsNull(CategoryType type);

    boolean existsByNameAndTypeAndUserIsNull(String name, CategoryType type);

}
