package com.todo.auth.controller;

import java.util.HashMap;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.todo.auth.dto.LoginRequest;
import com.todo.auth.dto.RegisterRequest;
import com.todo.auth.dto.ValidationRequest;
import com.todo.auth.service.AuthService;
import com.todo.auth.util.CookieUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final CookieUtil cookieUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("User Registered Successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        var response = authService.login(request);

        var body = new HashMap<String, String>();
        body.put("accessToken", response.accessToken());
        body.put("tokenType", response.tokenType());

        ResponseCookie cookie = cookieUtil.generateRefreshCookie(response.refreshToken());

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(body);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(value = "refresh_token", required = false) String refreshToken) {
        var response = authService.refresh(refreshToken);

        var body = new HashMap<String, String>();
        body.put("accessToken", response.accessToken());
        body.put("tokenType", response.tokenType());

        ResponseCookie cookie = cookieUtil.generateRefreshCookie(response.refreshToken());

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(body);
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validate(@Valid @RequestBody ValidationRequest request) {
        return ResponseEntity.ok(authService.validate(request.token()));

    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @CookieValue(value = "refresh_token", required = false) String refreshToken) {
        authService.logout(refreshToken);
        ResponseCookie cookie = cookieUtil.clearRefreshCookie();

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body("Logged out successfully");
    }
}
