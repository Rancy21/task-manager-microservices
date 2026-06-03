package com.todo.auth.util;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class CookieUtil {
    private final String REFRESH_TOKEN_COOKIE = "refresh_token";
    private final String REFRESH_PATH = "/api/auth";
    private final long MAX_AGE = 7 * 24 * 60 * 60;

    public ResponseCookie generateRefreshCookie(String refreshToken) {
        return ResponseCookie.from(REFRESH_TOKEN_COOKIE, refreshToken)
                .httpOnly(true)
                .secure(false)
                .sameSite("Strict").path(REFRESH_PATH)
                .maxAge(MAX_AGE)
                .build();
    }

    public ResponseCookie clearRefreshCookie() {
        return ResponseCookie.from(REFRESH_TOKEN_COOKIE, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Strict").path(REFRESH_PATH)
                .maxAge(0)
                .build();
    }
}
