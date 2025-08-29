package com.parkapp.repository;

import com.parkapp.entity.Review;
import com.parkapp.entity.User;
import com.parkapp.entity.Parking;
import com.parkapp.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    /**
     * Buscar reseñas por estacionamiento
     */
    List<Review> findByParking(Parking parking);

    /**
     * Buscar reseñas por estacionamiento ID
     */
    List<Review> findByParkingId(UUID parkingId);

    /**
     * Buscar reseñas por usuario
     */
    List<Review> findByUser(User user);

    /**
     * Buscar reseñas por usuario ID
     */
    List<Review> findByUserId(UUID userId);

    /**
     * Buscar reseña por reserva específica
     */
    Optional<Review> findByReservation(Reservation reservation);

    /**
     * Buscar reseñas por calificación
     */
    List<Review> findByRating(Integer rating);

    /**
     * Buscar reseñas por estacionamiento ordenadas por fecha (más recientes primero)
     */
    @Query("SELECT r FROM Review r WHERE r.parking = :parking ORDER BY r.createdAt DESC")
    List<Review> findByParkingOrderByCreatedAtDesc(@Param("parking") Parking parking);

    /**
     * Buscar reseñas por rango de calificación
     */
    @Query("SELECT r FROM Review r WHERE r.rating BETWEEN :minRating AND :maxRating ORDER BY r.createdAt DESC")
    List<Review> findByRatingRange(@Param("minRating") Integer minRating, @Param("maxRating") Integer maxRating);

    /**
     * Calcular calificación promedio de un estacionamiento
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.parking = :parking")
    Double calculateAverageRatingByParking(@Param("parking") Parking parking);

    /**
     * Contar reseñas por calificación para un estacionamiento específico
     */
    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.parking = :parking GROUP BY r.rating ORDER BY r.rating DESC")
    List<Object[]> countReviewsByRatingForParking(@Param("parking") Parking parking);

    /**
     * Buscar reseñas con comentarios (no vacías)
     */
    @Query("SELECT r FROM Review r WHERE r.comment IS NOT NULL AND r.comment != '' ORDER BY r.createdAt DESC")
    List<Review> findReviewsWithComments();

    /**
     * Buscar reseñas con comentarios para un estacionamiento específico
     */
    @Query("SELECT r FROM Review r WHERE r.parking = :parking AND r.comment IS NOT NULL AND r.comment != '' ORDER BY r.createdAt DESC")
    List<Review> findReviewsWithCommentsByParking(@Param("parking") Parking parking);

    /**
     * Buscar reseñas anónimas
     */
    List<Review> findByIsAnonymousTrue();

    /**
     * Buscar reseñas no anónimas
     */
    List<Review> findByIsAnonymousFalse();

    /**
     * Verificar si un usuario ya ha reseñado un estacionamiento específico
     */
    boolean existsByUserAndParking(User user, Parking parking);

    /**
     * Verificar si existe una reseña para una reserva específica
     */
    boolean existsByReservation(Reservation reservation);

    /**
     * Contar reseñas por estacionamiento
     */
    long countByParking(Parking parking);

    /**
     * Contar reseñas por usuario
     */
    long countByUser(User user);

    /**
     * Buscar las mejores reseñas (4-5 estrellas) para un estacionamiento
     */
    @Query("SELECT r FROM Review r WHERE r.parking = :parking AND r.rating >= 4 ORDER BY r.rating DESC, r.createdAt DESC")
    List<Review> findTopReviewsByParking(@Param("parking") Parking parking);

    /**
     * Buscar reseñas recientes (últimos 30 días) para un estacionamiento
     */
    @Query("SELECT r FROM Review r WHERE r.parking = :parking AND r.createdAt >= :thirtyDaysAgo ORDER BY r.createdAt DESC")
    List<Review> findRecentReviewsByParking(@Param("parking") Parking parking, @Param("thirtyDaysAgo") LocalDateTime thirtyDaysAgo);

    /**
     * Obtener estadísticas de calificación para un propietario (todos sus estacionamientos)
     */
    @Query("SELECT AVG(r.rating), COUNT(r) FROM Review r WHERE r.parking.owner = :owner")
    Object[] getOwnerRatingStatistics(@Param("owner") User owner);
}
