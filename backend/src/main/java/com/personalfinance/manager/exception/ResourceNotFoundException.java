package com.personalfinance.manager.exception;

public class ResourceNotFoundException extends RuntimeException {

    //Category không tồn tại hoặc không thuộc quyền sử dụng của người dùng.
    public ResourceNotFoundException(String message) {
        super(message);
    }
}