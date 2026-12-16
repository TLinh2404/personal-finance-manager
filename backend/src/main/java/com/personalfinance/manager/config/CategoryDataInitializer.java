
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

        List<String> defaultIncomeCategories = List.of(
                "Salary",
                "Bonus",
                "Investment",
                "Business",
                "Other"
        );

        initializeCategories(defaultExpenseCategories, CategoryType.EXPENSE);
        initializeCategories(defaultIncomeCategories, CategoryType.INCOME);
    }

    private void initializeCategories(
            List<String> categoryNames,
            CategoryType categoryType
    ) {

        for (String name : categoryNames) {

            boolean exists = categoryRepository
                    .existsByNameAndTypeAndUserIsNull(name, categoryType);

            if (!exists) {
                Category category = new Category(
                        name,
                        categoryType,
                        null,
                        true
                );

                categoryRepository.save(category);
            }
        }
    }
}
