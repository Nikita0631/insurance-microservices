package com.insurance.auth.service;

import com.insurance.auth.dto.ApiResponse;
import com.insurance.auth.dto.JwtResponse;
import com.insurance.auth.dto.LoginRequest;
import com.insurance.auth.dto.RegisterRequest;

public interface AuthService {
    ApiResponse register(RegisterRequest request);
    JwtResponse login(LoginRequest request);
}
