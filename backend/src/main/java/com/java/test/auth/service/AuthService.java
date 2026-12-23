package com.java.test.auth.service;

import com.java.test.auth.dto.response.AuthResponse;
import com.java.test.auth.dto.request.LoginRequest;
import com.java.test.auth.dto.request.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}