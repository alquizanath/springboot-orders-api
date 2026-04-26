package com.example.ordersapi.auth.dto;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long expiresInMs,
        AuthenticatedUserResponse user) {
}