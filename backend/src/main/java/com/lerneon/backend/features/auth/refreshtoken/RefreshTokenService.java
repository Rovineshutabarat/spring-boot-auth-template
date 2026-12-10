package com.lerneon.backend.features.auth.refreshtoken;

import java.util.Optional;

import com.lerneon.backend.features.user.User;
import com.lerneon.backend.models.payload.response.AuthResponse;

import jakarta.servlet.http.HttpServletResponse;

public interface RefreshTokenService {
    Optional<RefreshToken> findByToken(String token);

    RefreshToken generateRefreshToken(User user);

    AuthResponse refreshToken(HttpServletResponse response);

    void deletePreviousTokenByUser(User user);
}
