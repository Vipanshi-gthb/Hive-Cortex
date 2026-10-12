package com.hivecortex.service;

import com.hivecortex.config.JwtService;
import com.hivecortex.dto.AuthResponse;
import com.hivecortex.dto.LoginRequest;
import com.hivecortex.dto.RegisterRequest;
import com.hivecortex.entity.Role;
import com.hivecortex.entity.User;
import com.hivecortex.exception.BusinessRuleViolationException;
import com.hivecortex.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User(
                "pm@hivecortex.com",
                "encodedPassword",
                "PM User",
                Role.PROJECT_MANAGER
        );
        sampleUser.setId(UUID.randomUUID());
    }

    @Test
    void registerSuccessful() {
        RegisterRequest request = new RegisterRequest("pm@hivecortex.com", "secret123", "PM User", Role.PROJECT_MANAGER);

        when(userRepository.existsByEmail("pm@hivecortex.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(jwtService.generateToken(eq(sampleUser.getEmail()), eq(sampleUser.getId()), eq(sampleUser.getRole())))
                .thenReturn("mocked.jwt.token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("mocked.jwt.token", response.getToken());
        assertEquals("pm@hivecortex.com", response.getUser().getEmail());
        assertEquals(Role.PROJECT_MANAGER, response.getUser().getRole());
    }

    @Test
    void registerDuplicateEmailThrowsConflict() {
        RegisterRequest request = new RegisterRequest("pm@hivecortex.com", "secret123", "PM User", Role.PROJECT_MANAGER);
        when(userRepository.existsByEmail("pm@hivecortex.com")).thenReturn(true);

        assertThrows(BusinessRuleViolationException.class, () -> authService.register(request));
    }

    @Test
    void loginSuccessful() {
        LoginRequest request = new LoginRequest("pm@hivecortex.com", "secret123");

        when(userRepository.findByEmail("pm@hivecortex.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("secret123", "encodedPassword")).thenReturn(true);
        when(jwtService.generateToken(eq(sampleUser.getEmail()), eq(sampleUser.getId()), eq(sampleUser.getRole())))
                .thenReturn("mocked.jwt.token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mocked.jwt.token", response.getToken());
    }

    @Test
    void loginBadCredentialsThrowsException() {
        LoginRequest request = new LoginRequest("pm@hivecortex.com", "wrongPassword");

        when(userRepository.findByEmail("pm@hivecortex.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }
}
