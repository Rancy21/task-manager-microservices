package com.todo.auth.service;

import com.todo.auth.exception.InvalidTokenException;
import com.todo.auth.model.RefreshToken;
import com.todo.auth.model.User;
import com.todo.auth.repository.RefreshTokenRepository;

import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    public String createRefreshToken(UUID userId, long expirationMs) {
        String token = jwtService.generateRefreshToken();
        RefreshToken refreshToken = new RefreshToken();

        var user = new User();
        user.setId(userId);

        refreshToken.setUser(user);
        refreshToken.setExpiresAt(Instant.now().plusMillis(expirationMs));
        refreshToken.setToken(token);
        refreshTokenRepository.save(refreshToken);

        return token;
    }

    public UUID validateAndGetUserId(String token) {
        var refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(() -> {
            throw new InvalidTokenException("Invalid or expired token");
        });

        return refreshToken.getUser().getId();
    }

    public void revokeToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }
}
