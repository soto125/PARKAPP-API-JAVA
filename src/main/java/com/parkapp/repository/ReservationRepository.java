package com.parkapp.repository;

import com.parkapp.entity.Reservation;
import com.parkapp.entity.User;
import com.parkapp.entity.Parking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    /**
     * Buscar reservas por usuario
     */
    List<Reservation> findByUser(User user);

    /**
     * Buscar reservas por usuario ID
     */
    List<Reservation> findByUserId(UUID userId);

    /**
     * Buscar reservas por estacionamiento
     */
    List<Reservation> findByParking(Parking parking);

    /**
     * Buscar reservas por estacionamiento ID
     */
    List<Reservation> findByParkingId(UUID parkingId);

    /**
     * Buscar reservas por estado
     */
    List<Reservation> findByStatus(Reservation.ReservationStatus status);

    /**
     * Buscar reservas por estado de pago
     */
    List<Reservation> findByPaymentStatus(Reservation.PaymentStatus paymentStatus);

    /**
     * Buscar reservas activas de un usuario
     */
    @Query("SELECT r FROM Reservation r WHERE r.user = :user AND r.status IN ('CONFIRMED', 'ACTIVE') ORDER BY r.startTime ASC")
    List<Reservation> findActiveReservationsByUser(@Param("user") User user);

    /**
     * Buscar reservas históricas de un usuario
     */
    @Query("SELECT r FROM Reservation r WHERE r.user = :user ORDER BY r.createdAt DESC")
    List<Reservation> findUserReservationHistory(@Param("user") User user);

    /**
     * Buscar reservas futuras de un usuario
     */
    @Query("SELECT r FROM Reservation r WHERE r.user = :user AND r.startTime > :now AND r.status != 'CANCELLED' ORDER BY r.startTime ASC")
    List<Reservation> findUpcomingReservationsByUser(@Param("user") User user, @Param("now") LocalDateTime now);

    /**
     * Buscar reservas que se solapan con un período de tiempo en un estacionamiento específico
     */
    @Query("SELECT r FROM Reservation r WHERE r.parking = :parking AND " +
           "r.status IN ('CONFIRMED', 'ACTIVE') AND " +
           "((r.startTime <= :endTime AND r.endTime >= :startTime))")
    List<Reservation> findOverlappingReservations(@Param("parking") Parking parking, 
                                                 @Param("startTime") LocalDateTime startTime, 
                                                 @Param("endTime") LocalDateTime endTime);

    /**
     * Buscar reservas por rango de fechas
     */
    @Query("SELECT r FROM Reservation r WHERE r.startTime >= :startDate AND r.endTime <= :endDate ORDER BY r.startTime ASC")
    List<Reservation> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Buscar reservas que terminan antes de una fecha específica (para limpiar datos antiguos)
     */
    @Query("SELECT r FROM Reservation r WHERE r.endTime < :beforeDate AND r.status IN ('COMPLETED', 'CANCELLED')")
    List<Reservation> findCompletedReservationsBeforeDate(@Param("beforeDate") LocalDateTime beforeDate);

    /**
     * Buscar reservas pendientes de pago
     */
    @Query("SELECT r FROM Reservation r WHERE r.paymentStatus = 'PENDING' AND r.status != 'CANCELLED' ORDER BY r.createdAt ASC")
    List<Reservation> findPendingPaymentReservations();

    /**
     * Buscar reservas que necesitan recordatorio (próximas a iniciar)
     */
    @Query("SELECT r FROM Reservation r WHERE r.startTime BETWEEN :now AND :reminderTime AND r.status = 'CONFIRMED'")
    List<Reservation> findReservationsNeedingReminder(@Param("now") LocalDateTime now, @Param("reminderTime") LocalDateTime reminderTime);

    /**
     * Buscar reservas por placa de vehículo
     */
    List<Reservation> findByVehiclePlateContainingIgnoreCase(String vehiclePlate);

    /**
     * Contar reservas por usuario
     */
    long countByUser(User user);

    /**
     * Contar reservas por estacionamiento
     */
    long countByParking(Parking parking);

    /**
     * Contar reservas por estado
     */
    long countByStatus(Reservation.ReservationStatus status);

    /**
     * Buscar reservas de un propietario (a través de sus estacionamientos)
     */
    @Query("SELECT r FROM Reservation r WHERE r.parking.owner = :owner ORDER BY r.createdAt DESC")
    List<Reservation> findReservationsByParkingOwner(@Param("owner") User owner);

    /**
     * Calcular ingresos totales de un propietario por período
     */
    @Query("SELECT COALESCE(SUM(r.totalAmount), 0) FROM Reservation r WHERE " +
           "r.parking.owner = :owner AND " +
           "r.paymentStatus = 'PAID' AND " +
           "r.createdAt BETWEEN :startDate AND :endDate")
    Double calculateOwnerRevenue(@Param("owner") User owner, 
                               @Param("startDate") LocalDateTime startDate, 
                               @Param("endDate") LocalDateTime endDate);
}
