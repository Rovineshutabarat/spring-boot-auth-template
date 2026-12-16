package com.lerneon.backend.features.auth.services.impl;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lerneon.backend.features.auth.models.entities.RefreshToken;
import com.lerneon.backend.features.auth.models.payload.response.AuthResponse;
import com.lerneon.backend.features.auth.repositories.RefreshTokenRepository;
import com.lerneon.backend.features.auth.services.JwtService;
import com.lerneon.backend.features.auth.services.RefreshTokenService;
import com.lerneon.backend.features.user.models.entities.User;
import com.lerneon.backend.models.exceptions.AuthException;
import com.lerneon.backend.models.properties.RefreshTokenProperties;
import com.lerneon.backend.utils.CookieUtil;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final RefreshTokenProperties refreshTokenProperties;

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Transactional
    @Override
    public RefreshToken generateRefreshToken(User user) {
        this.deletePreviousTokenByUser(user);

        return refreshTokenRepository.save(RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expireAt(LocalDateTime.now().plus(refreshTokenProperties.getExpiration()))
                .build());
    }

    @Transactional
    @Override
    public AuthResponse refreshToken(HttpServletResponse response) {
        log.info("Refreshing jirr");
        Optional<String> refreshTokenCookie = CookieUtil.getCookie(refreshTokenProperties.getCookieName());

        if (refreshTokenCookie.isEmpty()) {
            throw new AuthException("Request does not contain Refresh token.");
        }

        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenCookie.get()).orElseThrow(
                () -> new AuthException("Refresh token was not found."));

        if (refreshToken.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new AuthException("Refresh token is already expired.");
        }

        RefreshToken newRefreshToken = generateRefreshToken(refreshToken.getUser());
        String accessToken = jwtService.generateAccessToken(newRefreshToken.getUser());

        CookieUtil.removeCookie(response, refreshTokenProperties.getCookieName());

        CookieUtil.setCookie(
                response,
                refreshTokenProperties.getCookieName(),
                newRefreshToken.getToken(),
                refreshTokenProperties.getExpiration());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .user(newRefreshToken.getUser())
                .build();
    }

    @Transactional
    @Override
    public void deletePreviousTokenByUser(User user) {
        refreshTokenRepository.deleteAllByUser(user);
    }
}
