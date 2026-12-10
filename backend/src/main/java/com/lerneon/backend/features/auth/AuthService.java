package com.lerneon.backend.features.auth;

import com.lerneon.backend.features.user.User;
import com.lerneon.backend.models.payload.request.LoginRequest;
import com.lerneon.backend.models.payload.request.RegisterRequest;
import com.lerneon.backend.models.payload.response.AuthResponse;

import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    AuthResponse login(HttpServletResponse response, LoginRequest loginRequest);

    User register(RegisterRequest registerRequest);

    void logout(HttpServletResponse response);
}
