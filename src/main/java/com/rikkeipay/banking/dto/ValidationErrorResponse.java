package com.rikkeipay.banking.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Record đại diện cho cấu trúc lỗi trả về khi request vi phạm các ràng buộc dữ liệu Validation.
 */
public record ValidationErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors
) {
    public static ValidationErrorResponse of(int status, String error, String message, Map<String, String> fieldErrors) {
        return new ValidationErrorResponse(LocalDateTime.now(), status, error, message, fieldErrors);
    }
}
