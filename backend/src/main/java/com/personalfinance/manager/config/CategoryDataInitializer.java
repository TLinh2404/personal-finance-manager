
package com.personalfinance.manager.config;

import com.personalfinance.manager.entity.Category;
import com.personalfinance.manager.entity.CategoryType;
import com.personalfinance.manager.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoryDataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public CategoryDataInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {

        List<String> defaultExpenseCategories = List.of(
                "Food & Dining",
                "Transportation",
                "Shopping",
                "Bills & Utilities",
                "Entertainment",
                "Healthcare",
                "Education",
                "Other"
        );

        for (String name : defaultExpenseCategories) {

            boolean exists = categoryRepository
                    .existsByNameAndTypeAndUserIsNull(
                            name,
                            CategoryType.EXPENSE
                    );

            if (!exists) {
                Category category = new Category(
                        name,
                        CategoryType.EXPENSE,
                        null,
                        true
                );

                categoryRepository.save(category);
            }
        }
    }
}
