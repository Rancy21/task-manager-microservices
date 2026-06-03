package com.todo.notification.dto;

import java.util.UUID;

public record NotificationResponse(String message, UUID userId) {
}
