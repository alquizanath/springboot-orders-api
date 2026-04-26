package com.example.ordersapi.auth;

import com.example.ordersapi.auth.dto.AuthResponse;
import com.example.ordersapi.auth.dto.AuthenticatedUserResponse;
import com.example.ordersapi.auth.dto.LoginRequest;
import com.example.ordersapi.auth.dto.RegisterRequest;
import com.example.ordersapi.users.AppUser;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/auth/me")
    public ResponseEntity<AuthenticatedUserResponse> getCurrentUser(
            @AuthenticationPrincipal AppUser currentUser) {
        AuthenticatedUserResponse response = AuthenticatedUserResponse.fromEntity(currentUser);

        return ResponseEntity.ok(response);
    }
}