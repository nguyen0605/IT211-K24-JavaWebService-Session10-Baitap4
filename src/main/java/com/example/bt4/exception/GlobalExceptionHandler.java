package com.example.bt4.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global Exception Handler - Xử lý ngoại lệ tập trung
 * Chuẩn hóa toàn bộ phản hồi lỗi về dạng JSON đồng nhất
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Xử lý BusinessException - Lỗi nghiệp vụ
     * HTTP 400 Bad Request + WARN log
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessException(BusinessException e) {
        log.warn("Lỗi nghiệp vụ: {}", e.getMessage());

        Map<String, Object> response = new HashMap<>();
        response.put("status", 400);
        response.put("errorCode", "PROMO_INVALID");
        response.put("message", e.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Xử lý Validation errors
     * HTTP 400 Bad Request + WARN log
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException e) {
        Map<String, String> fieldErrors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error -> {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
            log.warn("Validation lỗi - field={}, message={}", error.getField(), error.getDefaultMessage());
        });

        Map<String, Object> response = new HashMap<>();
        response.put("status", 400);
        response.put("errorCode", "VALIDATION_FAILED");
        response.put("message", "Dữ liệu đầu vào không hợp lệ");
        response.put("errors", fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Xử lý tất cả Exception không xác định - Lỗi hệ thống
     * HTTP 500 Internal Server Error + ERROR log kèm Stack Trace
     * Ẩn hoàn toàn Stack Trace với Client
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception e) {
        log.error("Lỗi hệ thống nghiêm trọng: {}", e.getMessage(), e);

        Map<String, Object> response = new HashMap<>();
        response.put("status", 500);
        response.put("message", "Lỗi máy chủ nội bộ. Vui lòng liên hệ quản trị viên");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
