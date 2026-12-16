package com.lerneon.backend.features.auth.services;

import com.lerneon.backend.features.auth.models.payload.request.LoginRequest;
import com.lerneon.backend.features.auth.models.payload.request.RegisterRequest;
import com.lerneon.backend.features.auth.models.payload.response.AuthResponse;
import com.lerneon.backend.features.user.models.entities.User;

import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    AuthResponse login(HttpServletResponse response, LoginRequest loginRequest);

    User register(RegisterRequest registerRequest);

    void logout(HttpServletResponse response);
}
