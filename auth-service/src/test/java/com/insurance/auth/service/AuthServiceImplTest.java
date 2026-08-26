package com.insurance.auth.service;

import com.insurance.auth.config.JwtUtil;
import com.insurance.auth.dto.LoginRequest;
import com.insurance.auth.dto.RegisterRequest;
import com.insurance.auth.entity.Role;
import com.insurance.auth.entity.User;
import com.insurance.auth.exception.InvalidCredentialsException;
import com.insurance.auth.exception.ResourceAlreadyExistsException;
import com.insurance.auth.repository.UserRepository;
import com.insurance.auth.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private User existingUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest("johndoe", "password123", "john@example.com", Role.CUSTOMER);
        existingUser = User.builder()
                .id(1L)
                .username("johndoe")
                .password("encodedPassword")
                .email("john@example.com")
                .role(Role.CUSTOMER)
                .enabled(true)
                .build();
    }

    @Test
    void register_shouldThrow_whenUsernameAlreadyExists() {
        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> authService.register(registerRequest));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldSaveUser_whenValidRequest() {
        when(userRepository.existsByUsername("johndoe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        authService.register(registerRequest);

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void login_shouldThrow_whenUserNotFound() {
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.empty());

        LoginRequest loginRequest = new LoginRequest("johndoe", "password123");
        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginRequest));
    }

    @Test
    void login_shouldReturnToken_whenCredentialsValid() {
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("johndoe", "CUSTOMER")).thenReturn("mocked-jwt-token");

        LoginRequest loginRequest = new LoginRequest("johndoe", "password123");
        var response = authService.login(loginRequest);

        assertEquals("mocked-jwt-token", response.getToken());
        assertEquals("CUSTOMER", response.getRole());
    }
}
