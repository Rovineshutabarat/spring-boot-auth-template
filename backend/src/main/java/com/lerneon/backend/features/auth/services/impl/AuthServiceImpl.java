package com.lerneon.backend.features.auth.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.lerneon.backend.features.auth.models.entities.RefreshToken;
import com.lerneon.backend.features.auth.models.payload.request.LoginRequest;
import com.lerneon.backend.features.auth.models.payload.request.RegisterRequest;
import com.lerneon.backend.features.auth.models.payload.response.AuthResponse;
import com.lerneon.backend.features.auth.services.AuthService;
import com.lerneon.backend.features.auth.services.JwtService;
import com.lerneon.backend.features.auth.services.OneTimePasswordService;
import com.lerneon.backend.features.auth.services.RefreshTokenService;
import com.lerneon.backend.features.role.models.entities.Role;
import com.lerneon.backend.features.role.repositories.RoleRepository;
import com.lerneon.backend.features.user.models.entities.User;
import com.lerneon.backend.features.user.services.UserService;
import com.lerneon.backend.models.enums.AccountProvider;
import com.lerneon.backend.models.enums.VerificationType;
import com.lerneon.backend.models.exceptions.AuthException;
import com.lerneon.backend.models.exceptions.ResourceNotFoundException;
import com.lerneon.backend.models.properties.RefreshTokenProperties;
import com.lerneon.backend.utils.CookieUtil;
import com.lerneon.backend.utils.RequestUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenProperties refreshTokenProperties;
    private final OneTimePasswordService oneTimePasswordService;

    @Override
    public AuthResponse login(HttpServletResponse response, LoginRequest loginRequest) {
        try {
            CookieUtil.removeCookie(response, refreshTokenProperties.getCookieName());

            User user = userService.findUserByEmail(loginRequest.getEmail());

            if (user.getAccountProvider().equals(AccountProvider.GOOGLE)) {
                throw new AuthException(
                        "You’ve previously signed up using Google. Please continue with Google to log in.");
            }

            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmail(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            String accessToken = jwtService.generateAccessToken(user);
            RefreshToken refreshToken = refreshTokenService.generateRefreshToken(user);

            CookieUtil.setCookie(response, refreshTokenProperties.getCookieName(),
                    refreshToken.getToken(), refreshTokenProperties.getExpiration());

            log.info("{}", refreshTokenProperties.getExpiration().toDays());

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .user(user)
                    .build();

        } catch (BadCredentialsException exception) {
            throw new AuthException("Invalid email or password.");
        } catch (Exception exception) {
            throw new AuthException(exception.getMessage());
        }
    }

    @Override
    public User register(RegisterRequest registerRequest) {
        HttpServletRequest request = RequestUtil.getCurrentRequest();

        if (userService.existByEmail(registerRequest.getEmail())) {
            throw new AuthException("Email already taken.");
        }

        List<Role> defaultRoles = new ArrayList<>();
        defaultRoles.add(roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new ResourceNotFoundException("Default role was not found.")));

        User user = userService.createUser(User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .isVerified(false)
                .canUpdatePassword(false)
                .accountProvider(AccountProvider.LOCAL)
                .roles(defaultRoles)
                .ipAddress(request.getRemoteAddr())
                .userAgent(request.getHeader("User-Agent"))
                .build());

        oneTimePasswordService.sendOneTimePasswordMail(user.getEmail(), VerificationType.ACCOUNT_VERIFICATION);

        return user;
    }

    @Override
    public void logout(HttpServletResponse response) {
        Optional<String> refreshTokenCookie = CookieUtil.getCookie(refreshTokenProperties.getCookieName());

        refreshTokenCookie.flatMap(refreshTokenService::findByToken)
                .ifPresent(refreshToken -> refreshTokenService
                        .deletePreviousTokenByUser(refreshToken.getUser()));

        CookieUtil.removeCookie(response, refreshTokenProperties.getCookieName());
        SecurityContextHolder.clearContext();
    }

}
