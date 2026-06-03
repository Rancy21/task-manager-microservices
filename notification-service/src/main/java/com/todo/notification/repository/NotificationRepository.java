package com.todo.notification.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.todo.notification.dto.NotificationResponse;
import com.todo.notification.model.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    @Query("""
            select new com.todo.notification.dto.NotificationResponse(n.message, n.userId) from Notification n
            where n.userId = ?1
            order by n.createdAt desc
            """)
    List<NotificationResponse> findAllByUserId(UUID userId);
}
