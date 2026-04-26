package com.example.ordersapi.auth.dto;

import com.example.ordersapi.users.AppUser;
import java.time.LocalDateTime;

public record AuthenticatedUserResponse(
        Long id,
        String fullName,
        String email,
        String role,
        LocalDateTime createdAt) {
    public static AuthenticatedUserResponse fromEntity(AppUser user) {
        return new AuthenticatedUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                user.getCreatedAt());
    }
}