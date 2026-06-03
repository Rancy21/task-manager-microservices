package com.todo.notification.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.todo.notification.dto.NotificationRequest;
import com.todo.notification.security.JwtFilter.UserPrincipal;
import com.todo.notification.service.NotificationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<?> sendNotification(@Valid @RequestBody NotificationRequest request) {
        var principal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        notificationService.saveNotifications(request, principal.userId());

        return ResponseEntity.ok("Successfully sent notifications");
    }

    @GetMapping
    public ResponseEntity<?> fetchNotifications() {
        var principal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(notificationService.findAllByUser(principal.userId()));
    }

}
