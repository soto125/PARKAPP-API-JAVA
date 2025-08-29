package com.parkapp.repository;

import com.parkapp.entity.Notification;
import com.parkapp.entity.User;
import com.parkapp.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    /**
     * Buscar notificaciones por usuario
     */
    List<Notification> findByUser(User user);

    /**
     * Buscar notificaciones por usuario ID
     */
    List<Notification> findByUserId(UUID userId);

    /**
     * Buscar notificaciones no leídas por usuario
     */
    List<Notification> findByUserAndReadFalse(User user);

    /**
     * Buscar notificaciones leídas por usuario
     */
    List<Notification> findByUserAndReadTrue(User user);

    /**
     * Buscar notificaciones por usuario ordenadas por fecha (más recientes primero)
     */
    @Query("SELECT n FROM Notification n WHERE n.user = :user ORDER BY n.createdAt DESC")
    List<Notification> findByUserOrderByCreatedAtDesc(@Param("user") User user);

    /**
     * Buscar notificaciones no leídas por usuario ordenadas por fecha
     */
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.read = false ORDER BY n.createdAt DESC")
    List<Notification> findUnreadByUserOrderByCreatedAtDesc(@Param("user") User user);

    /**
     * Buscar notificaciones por tipo
     */
    List<Notification> findByType(Notification.NotificationType type);

    /**
     * Buscar notificaciones por tipo y usuario
     */
    List<Notification> findByUserAndType(User user, Notification.NotificationType type);

    /**
     * Buscar notificaciones relacionadas con una reserva específica
     */
    List<Notification> findByRelatedReservation(Reservation reservation);

    /**
     * Buscar notificaciones por rango de fechas
     */
    @Query("SELECT n FROM Notification n WHERE n.createdAt BETWEEN :startDate AND :endDate ORDER BY n.createdAt DESC")
    List<Notification> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Buscar notificaciones antiguas para limpieza (más viejas que X días)
     */
    @Query("SELECT n FROM Notification n WHERE n.createdAt < :beforeDate AND n.read = true")
    List<Notification> findOldReadNotifications(@Param("beforeDate") LocalDateTime beforeDate);

    /**
     * Contar notificaciones no leídas por usuario
     */
    long countByUserAndReadFalse(User user);

    /**
     * Contar notificaciones por usuario
     */
    long countByUser(User user);

    /**
     * Contar notificaciones por tipo
     */
    long countByType(Notification.NotificationType type);

    /**
     * Marcar todas las notificaciones de un usuario como leídas
     */
    @Modifying
    @Query("UPDATE Notification n SET n.read = true, n.readAt = :readAt WHERE n.user = :user AND n.read = false")
    int markAllAsReadByUser(@Param("user") User user, @Param("readAt") LocalDateTime readAt);

    /**
     * Buscar notificaciones promocionales activas
     */
    @Query("SELECT n FROM Notification n WHERE n.type = 'PROMOTIONAL' ORDER BY n.createdAt DESC")
    List<Notification> findPromotionalNotifications();

    /**
     * Buscar notificaciones del sistema
     */
    @Query("SELECT n FROM Notification n WHERE n.type IN ('SYSTEM_MAINTENANCE', 'GENERAL') ORDER BY n.createdAt DESC")
    List<Notification> findSystemNotifications();

    /**
     * Buscar notificaciones recientes (últimas 24 horas) para un usuario
     */
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.createdAt >= :since ORDER BY n.createdAt DESC")
    List<Notification> findRecentNotificationsByUser(@Param("user") User user, @Param("since") LocalDateTime since);

    /**
     * Eliminar notificaciones antiguas leídas
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.createdAt < :beforeDate AND n.read = true")
    int deleteOldReadNotifications(@Param("beforeDate") LocalDateTime beforeDate);
}
