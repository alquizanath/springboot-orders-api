package com.example.ordersapi.common.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ValidationErrorResponse(
        int statusCode,
        String error,
        String message,
        String path,
        List<FieldErrorResponse> errors,
        LocalDateTime timestamp) {
}