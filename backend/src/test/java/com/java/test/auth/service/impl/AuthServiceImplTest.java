package com.java.test.auth.service.impl;

import com.java.test.auth.dto.request.LoginRequest;
import com.java.test.auth.dto.request.RegisterRequest;
import com.java.test.auth.dto.response.AuthResponse;
import com.java.test.auth.entity.Role;
import com.java.test.auth.entity.User;
import com.java.test.auth.repository.UserRepository;
import com.java.test.auth.security.CustomUserDetailsService;
import com.java.test.auth.security.JwtService;
import com.java.test.common.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_shouldSaveUserAndReturnToken() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("wahyu");
        request.setEmail("wahyu@example.com");
        request.setPassword("password123");

        UserDetails userDetails = mock(UserDetails.class);

        when(userRepository.existsByUsername("wahyu")).thenReturn(false);
        when(userRepository.existsByEmail("wahyu@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-pass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userDetailsService.loadUserByUsername("wahyu")).thenReturn(userDetails);
        when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("mock-jwt-token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("wahyu", response.getUsername());
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("USER", response.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowBadRequest_whenUsernameExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("admin");
        request.setEmail("new@example.com");
        request.setPassword("password123");

        when(userRepository.existsByUsername("admin")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_shouldThrowBadRequest_whenEmailExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("admin@example.com");
        request.setPassword("password123");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_shouldAuthenticateAndReturnToken() {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("admin123");

        User user = User.builder()
                .username("admin")
                .email("admin@example.com")
                .role(Role.ADMIN)
                .build();

        UserDetails userDetails = mock(UserDetails.class);

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);
        when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("admin-jwt-token");

        AuthResponse response = authService.login(request);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertEquals("admin-jwt-token", response.getToken());
        assertEquals("admin", response.getUsername());
    }
}