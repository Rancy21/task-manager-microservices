package com.todo.auth.dto;

public record AuthResponse(
                String accessToken,
                String refreshToken,
                String tokenType) {
}
