package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.AuthResponse;
import com.stockpilot.backend.dto.LoginRequest;
import com.stockpilot.backend.dto.RegisterRequest;
import com.stockpilot.backend.dto.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
