package com.studyassistant.service;

import com.studyassistant.dto.AuthDtos.AuthResponse;
import com.studyassistant.dto.AuthDtos.LoginRequest;
import com.studyassistant.dto.AuthDtos.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
