package com.example.ordersapi.common.dto;

public record FieldErrorResponse(
        String field,
        String message) {
}