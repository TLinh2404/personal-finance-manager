package com.personalfinance.manager.exception;

public class InvalidExpenseFilterException extends RuntimeException {

    public InvalidExpenseFilterException(String message) {
        super(message);
    }
}
