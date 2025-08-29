package com.parkapp.controller;

import com.parkapp.dto.NotificationDto;
import com.parkapp.entity.Notification.NotificationType;
import com.parkapp.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<NotificationDto>> getAllNotifications() {
        List<NotificationDto> notifications = notificationService.getAllNotifications();
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationDto> getNotificationById(@PathVariable UUID id) {
        return notificationService.getNotificationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationDto>> getNotificationsByUser(@PathVariable UUID userId) {
        List<NotificationDto> notifications = notificationService.getNotificationsByUser(userId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<List<NotificationDto>> getUnreadNotificationsByUser(@PathVariable UUID userId) {
        List<NotificationDto> notifications = notificationService.getUnreadNotificationsByUser(userId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/user/{userId}/unread/count")
    public ResponseEntity<Long> getUnreadCountByUser(@PathVariable UUID userId) {
        Long count = notificationService.getUnreadCountByUser(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<NotificationDto>> getNotificationsByType(@PathVariable NotificationType type) {
        List<NotificationDto> notifications = notificationService.getNotificationsByType(type);
        return ResponseEntity.ok(notifications);
    }

    @PostMapping
    public ResponseEntity<NotificationDto> createNotification(@RequestBody NotificationDto notificationDto) {
        try {
            NotificationDto createdNotification = notificationService.createNotification(notificationDto);
            return ResponseEntity.ok(createdNotification);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<NotificationDto> createNotificationForUser(
            @PathVariable UUID userId,
            @RequestParam String title,
            @RequestParam String message,
            @RequestParam NotificationType type) {
        try {
            NotificationDto createdNotification = notificationService.createNotificationForUser(userId, title, message, type);
            return ResponseEntity.ok(createdNotification);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}/mark-read")
    public ResponseEntity<Void> markAsRead(@PathVariable UUID id) {
        if (notificationService.markAsRead(id)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}/mark-unread")
    public ResponseEntity<Void> markAsUnread(@PathVariable UUID id) {
        if (notificationService.markAsUnread(id)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/user/{userId}/mark-all-read")
    public ResponseEntity<Integer> markAllAsReadForUser(@PathVariable UUID userId) {
        try {
            int markedCount = notificationService.markAllAsReadForUser(userId);
            return ResponseEntity.ok(markedCount);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable UUID id) {
        if (notificationService.deleteNotification(id)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/user/{userId}/old")
    public ResponseEntity<Integer> deleteOldNotifications(@PathVariable UUID userId) {
        try {
            // Eliminar notificaciones leídas más antiguas que 30 días
            LocalDateTime beforeDate = LocalDateTime.now().minusDays(30);
            int deletedCount = notificationService.deleteOldNotifications(userId, beforeDate);
            return ResponseEntity.ok(deletedCount);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/user/{userId}/all")
    public ResponseEntity<Integer> deleteAllNotificationsForUser(@PathVariable UUID userId) {
        try {
            int deletedCount = notificationService.deleteAllNotificationsForUser(userId);
            return ResponseEntity.ok(deletedCount);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
