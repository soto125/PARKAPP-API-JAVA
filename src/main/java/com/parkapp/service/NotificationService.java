package com.parkapp.service;

import com.parkapp.dto.NotificationDto;
import com.parkapp.entity.Notification;
import com.parkapp.entity.Notification.NotificationType;
import com.parkapp.entity.User;
import com.parkapp.repository.NotificationRepository;
import com.parkapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    public List<NotificationDto> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<NotificationDto> getNotificationById(UUID id) {
        return notificationRepository.findById(id)
                .map(this::convertToDto);
    }

    public List<NotificationDto> getNotificationsByUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return notificationRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<NotificationDto> getUnreadNotificationsByUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return notificationRepository.findUnreadByUserOrderByCreatedAtDesc(user).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<NotificationDto> getNotificationsByType(NotificationType type) {
        return notificationRepository.findByType(type).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Long getUnreadCountByUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return (long) notificationRepository.findByUserAndReadFalse(user).size();
    }

    public NotificationDto createNotification(NotificationDto notificationDto) {
        // Verificar que el usuario exists
        User user = userRepository.findById(notificationDto.getUserId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Notification notification = convertToEntity(notificationDto);
        notification.setUser(user);
        notification.setRead(false); // Por defecto no leída

        Notification savedNotification = notificationRepository.save(notification);
        return convertToDto(savedNotification);
    }

    public NotificationDto createNotificationForUser(UUID userId, String title, String message, 
                                                    NotificationType type) {
        NotificationDto notificationDto = new NotificationDto();
        notificationDto.setUserId(userId);
        notificationDto.setTitle(title);
        notificationDto.setMessage(message);
        notificationDto.setType(type);
        
        return createNotification(notificationDto);
    }

    public boolean markAsRead(UUID id) {
        return notificationRepository.findById(id)
                .map(notification -> {
                    notification.setRead(true);
                    notificationRepository.save(notification);
                    return true;
                })
                .orElse(false);
    }

    public boolean markAsUnread(UUID id) {
        return notificationRepository.findById(id)
                .map(notification -> {
                    notification.setRead(false);
                    notificationRepository.save(notification);
                    return true;
                })
                .orElse(false);
    }

    public int markAllAsReadForUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        List<Notification> unreadNotifications = notificationRepository
                .findByUserAndReadFalse(user);
        
        for (Notification notification : unreadNotifications) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
        
        return unreadNotifications.size();
    }

    public boolean deleteNotification(UUID id) {
        if (notificationRepository.existsById(id)) {
            notificationRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public int deleteOldNotifications(UUID userId, LocalDateTime beforeDate) {
        // Simplificado - eliminar todas las notificaciones del usuario que están marcadas como leídas
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        List<Notification> readNotifications = notificationRepository.findByUserAndReadTrue(user);
        notificationRepository.deleteAll(readNotifications);
        return readNotifications.size();
    }

    public int deleteAllNotificationsForUser(UUID userId) {
        List<Notification> userNotifications = notificationRepository.findByUserId(userId);
        notificationRepository.deleteAll(userNotifications);
        return userNotifications.size();
    }

    private NotificationDto convertToDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setUserId(notification.getUser().getId());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setIsRead(notification.getRead());
        dto.setCreatedAt(notification.getCreatedAt());
        
        // Información adicional del usuario
        dto.setUserName(notification.getUser().getName());
        dto.setUserEmail(notification.getUser().getEmail());
        
        return dto;
    }

    private Notification convertToEntity(NotificationDto dto) {
        Notification notification = new Notification();
        notification.setTitle(dto.getTitle());
        notification.setMessage(dto.getMessage());
        notification.setType(dto.getType());
        return notification;
    }
}
