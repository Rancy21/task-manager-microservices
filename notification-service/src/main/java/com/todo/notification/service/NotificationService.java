package com.todo.notification.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.todo.notification.dto.NotificationRequest;
import com.todo.notification.dto.NotificationResponse;
import com.todo.notification.model.Notification;
import com.todo.notification.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public void saveNotifications(NotificationRequest request, UUID userId) {
        var notification = new Notification();
        notification.setMessage(request.message());
        notification.setUserId(userId);

        notificationRepository.save(notification);

        log.info("Notification sent to user: " + userId);
    }

    public List<NotificationResponse> findAllByUser(UUID userId) {
        return notificationRepository.findAllByUserId(userId);
    }
}
