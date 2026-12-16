package com.lerneon.backend.features.auth.services;

import java.util.Optional;

import com.lerneon.backend.features.auth.models.entities.RefreshToken;
import com.lerneon.backend.features.auth.models.payload.response.AuthResponse;
import com.lerneon.backend.features.user.models.entities.User;

import jakarta.servlet.http.HttpServletResponse;

public interface RefreshTokenService {
    Optional<RefreshToken> findByToken(String token);

    RefreshToken generateRefreshToken(User user);

    AuthResponse refreshToken(HttpServletResponse response);

    void deletePreviousTokenByUser(User user);
}
