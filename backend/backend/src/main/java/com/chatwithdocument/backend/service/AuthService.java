package com.chatwithdocument.backend.service;

import com.chatwithdocument.backend.dto.request.LoginRequest;
import com.chatwithdocument.backend.dto.request.RegisterRequest;
import com.chatwithdocument.backend.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(String refreshToken);

    void logout(String userEmail);
}