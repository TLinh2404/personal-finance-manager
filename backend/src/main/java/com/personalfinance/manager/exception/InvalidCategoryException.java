package com.personalfinance.manager.exception;

// Category tồn tại nhưng không phải danh mục EXPENSE.
public class InvalidCategoryException extends RuntimeException {

    public InvalidCategoryException(String message) {
        super(message);
    }
}