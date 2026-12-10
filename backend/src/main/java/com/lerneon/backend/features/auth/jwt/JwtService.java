package com.lerneon.backend.features.auth.jwt;

import java.security.Key;
import java.util.List;
import java.util.Map;

import com.lerneon.backend.features.user.User;

import io.jsonwebtoken.Claims;

public interface JwtService {
    Key getPrivateKey();

    String generateAccessToken(User user);

    Claims extractAllClaims(String token);

    Boolean isValidToken(String token);

    Map<String, Object> setClaims(User user);

    String extractEmail(String token);

    List<String> extractRoles(String token);
}
