package com.example.ordersapi.auth;

import com.example.ordersapi.auth.dto.AuthResponse;
import com.example.ordersapi.auth.dto.AuthenticatedUserResponse;
import com.example.ordersapi.auth.dto.LoginRequest;
import com.example.ordersapi.auth.dto.RegisterRequest;
import com.example.ordersapi.auth.exception.EmailAlreadyTakenException;
import com.example.ordersapi.auth.exception.InvalidCredentialsException;
import com.example.ordersapi.security.JwtService;
import com.example.ordersapi.users.AppUser;
import com.example.ordersapi.users.AppUserRepository;
import com.example.ordersapi.users.UserRole;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        if (appUserRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyTakenException(normalizedEmail);
        }

        String passwordHash = passwordEncoder.encode(request.getPassword());

        AppUser user = new AppUser(
                request.getFullName(),
                normalizedEmail,
                passwordHash,
                UserRole.USER);

        AppUser savedUser = appUserRepository.save(user);
        String accessToken = jwtService.generateToken(savedUser);

        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtService.getExpirationMs(),
                AuthenticatedUserResponse.fromEntity(savedUser));
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        AppUser user = appUserRepository.findByEmail(normalizedEmail)
                .orElseThrow(InvalidCredentialsException::new);

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash());

        if (!passwordMatches) {
            throw new InvalidCredentialsException();
        }

        String accessToken = jwtService.generateToken(user);

        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtService.getExpirationMs(),
                AuthenticatedUserResponse.fromEntity(user));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}