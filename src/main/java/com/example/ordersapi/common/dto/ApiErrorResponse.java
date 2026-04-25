package com.example.ordersapi.common.dto;

import java.time.LocalDateTime;

public record ApiErrorResponse(
        int statusCode,
        String error,
        String message,
        String path,
        LocalDateTime timestamp) {
}