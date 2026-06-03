package com.example.bt4.exception;

/**
 * Custom exception cho các lỗi nghiệp vụ khuyến mãi
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
