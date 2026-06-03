package com.todo.auth.service;

import java.util.Collections;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.todo.auth.dto.AuthResponse;
import com.todo.auth.dto.LoginRequest;
import com.todo.auth.dto.RegisterRequest;
import com.todo.auth.dto.ValidationResponse;
import com.todo.auth.exception.EmailAlreadyExistsException;
import com.todo.auth.exception.InvalidCredentialsException;
import com.todo.auth.model.User;
import com.todo.auth.repository.UserRepository;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email Already Exists");
        }

        String passwordHash = passwordEncoder.encode(request.password());

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(passwordHash);

        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository
                .findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or passowrd"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String accessToken = jwtService.generateAccessToken(user.getId());
        String refreshToken = refreshTokenService.createRefreshToken(
                user.getId(),
                refreshTokenExpiration);

        return new AuthResponse(accessToken, refreshToken, "Bearer");
    }

    public ValidationResponse validate(String token) {
        Claims claims = jwtService.validateToken(token);
        String userId = claims.getSubject();

        var authentication = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());

        SecurityContextHolder.getContext().setAuthentication(authentication);

        return new ValidationResponse(token, userId);
    }

    public AuthResponse refresh(String refreshToken) {
        UUID userId = refreshTokenService.validateAndGetUserId(
                refreshToken);

        String newAccessToken = jwtService.generateAccessToken(userId);
        String newRefreshToken = refreshTokenService.createRefreshToken(
                userId,
                refreshTokenExpiration);
        refreshTokenService.revokeToken(refreshToken);

        return new AuthResponse(newAccessToken, newRefreshToken, "Bearer");
    }

    public void logout(String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
    }
}
