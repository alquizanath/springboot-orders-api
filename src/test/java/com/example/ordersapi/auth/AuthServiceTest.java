package com.example.ordersapi.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.ordersapi.auth.dto.AuthResponse;
import com.example.ordersapi.auth.dto.LoginRequest;
import com.example.ordersapi.auth.dto.RegisterRequest;
import com.example.ordersapi.auth.exception.EmailAlreadyTakenException;
import com.example.ordersapi.auth.exception.InvalidCredentialsException;
import com.example.ordersapi.security.JwtService;
import com.example.ordersapi.users.AppUser;
import com.example.ordersapi.users.AppUserRepository;
import com.example.ordersapi.users.UserRole;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_ShouldCreateUserAndReturnToken_WhenEmailIsAvailable() {
        RegisterRequest request = new RegisterRequest();

        ReflectionTestUtils.setField(request, "fullName", "Nathaniel Alquiza");
        ReflectionTestUtils.setField(request, "email", "NATH@example.com");
        ReflectionTestUtils.setField(request, "password", "password123");

        when(appUserRepository.existsByEmail("nath@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed-password");
        when(appUserRepository.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser user = invocation.getArgument(0);
            ReflectionTestUtils.setField(user, "id", 1L);
            return user;
        });
        when(jwtService.generateToken(any(AppUser.class))).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        AuthResponse response = authService.register(request);

        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.expiresInMs()).isEqualTo(3600000L);
        assertThat(response.user().id()).isEqualTo(1L);
        assertThat(response.user().fullName()).isEqualTo("Nathaniel Alquiza");
        assertThat(response.user().email()).isEqualTo("nath@example.com");
        assertThat(response.user().role()).isEqualTo("USER");

        verify(appUserRepository).existsByEmail("nath@example.com");
        verify(passwordEncoder).encode("password123");
        verify(appUserRepository).save(any(AppUser.class));
        verify(jwtService).generateToken(any(AppUser.class));
    }

    @Test
    void register_ShouldThrowEmailAlreadyTakenException_WhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest();

        ReflectionTestUtils.setField(request, "fullName", "Nathaniel Alquiza");
        ReflectionTestUtils.setField(request, "email", "nath@example.com");
        ReflectionTestUtils.setField(request, "password", "password123");

        when(appUserRepository.existsByEmail("nath@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(EmailAlreadyTakenException.class)
                .hasMessage("Email nath@example.com is already taken");

        verify(appUserRepository).existsByEmail("nath@example.com");
        verify(appUserRepository, never()).save(any(AppUser.class));
        verify(passwordEncoder, never()).encode("password123");
    }

    @Test
    void login_ShouldReturnToken_WhenCredentialsAreValid() {
        LoginRequest request = new LoginRequest();

        ReflectionTestUtils.setField(request, "email", "nath@example.com");
        ReflectionTestUtils.setField(request, "password", "password123");

        AppUser user = new AppUser(
                "Nathaniel Alquiza",
                "nath@example.com",
                "hashed-password",
                UserRole.USER);
        ReflectionTestUtils.setField(user, "id", 1L);

        when(appUserRepository.findByEmail("nath@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashed-password")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        AuthResponse response = authService.login(request);

        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.user().email()).isEqualTo("nath@example.com");

        verify(appUserRepository).findByEmail("nath@example.com");
        verify(passwordEncoder).matches("password123", "hashed-password");
    }

    @Test
    void login_ShouldThrowInvalidCredentialsException_WhenPasswordIsWrong() {
        LoginRequest request = new LoginRequest();

        ReflectionTestUtils.setField(request, "email", "nath@example.com");
        ReflectionTestUtils.setField(request, "password", "wrong-password");

        AppUser user = new AppUser(
                "Nathaniel Alquiza",
                "nath@example.com",
                "hashed-password",
                UserRole.USER);

        when(appUserRepository.findByEmail("nath@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "hashed-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");

        verify(jwtService, never()).generateToken(any(AppUser.class));
    }

    @Test
    void login_ShouldThrowInvalidCredentialsException_WhenUserDoesNotExist() {
        LoginRequest request = new LoginRequest();

        ReflectionTestUtils.setField(request, "email", "missing@example.com");
        ReflectionTestUtils.setField(request, "password", "password123");

        when(appUserRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");

        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtService, never()).generateToken(any(AppUser.class));
    }
}