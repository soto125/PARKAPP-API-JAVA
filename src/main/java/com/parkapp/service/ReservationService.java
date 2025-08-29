package com.parkapp.service;

import com.parkapp.dto.ReservationDto;
import com.parkapp.entity.Reservation;
import com.parkapp.entity.Reservation.ReservationStatus;
import com.parkapp.entity.User;
import com.parkapp.entity.Parking;
import com.parkapp.repository.ReservationRepository;
import com.parkapp.repository.UserRepository;
import com.parkapp.repository.ParkingRepository;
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
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ParkingRepository parkingRepository;

    public List<ReservationDto> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<ReservationDto> getReservationById(UUID id) {
        return reservationRepository.findById(id)
                .map(this::convertToDto);
    }

    public List<ReservationDto> getReservationsByUser(UUID userId) {
        return reservationRepository.findByUserId(userId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ReservationDto> getReservationsByParking(UUID parkingId) {
        return reservationRepository.findByParkingId(parkingId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ReservationDto> getReservationsByStatus(ReservationStatus status) {
        return reservationRepository.findByStatus(status).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ReservationDto> getActiveReservations() {
        return reservationRepository.findByStatus(ReservationStatus.CONFIRMED).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ReservationDto> getReservationsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return reservationRepository.findByDateRange(startDate, endDate).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public boolean checkAvailability(UUID parkingId, LocalDateTime startTime, LocalDateTime endTime) {
        Parking parking = parkingRepository.findById(parkingId)
                .orElseThrow(() -> new RuntimeException("Parking no encontrado"));
        
        List<Reservation> conflictingReservations = reservationRepository
                .findOverlappingReservations(parking, startTime, endTime);
        return conflictingReservations.isEmpty();
    }

    public ReservationDto createReservation(ReservationDto reservationDto) {
        // Verificar que el usuario existe
        User user = userRepository.findById(reservationDto.getUserId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar que el parking existe
        Parking parking = parkingRepository.findById(reservationDto.getParkingId())
                .orElseThrow(() -> new RuntimeException("Parking no encontrado"));

        // Verificar disponibilidad
        if (!checkAvailability(reservationDto.getParkingId(), 
                               reservationDto.getStartTime(), 
                               reservationDto.getEndTime())) {
            throw new RuntimeException("El parking no está disponible en el horario seleccionado");
        }

        Reservation reservation = convertToEntity(reservationDto);
        reservation.setUser(user);
        reservation.setParking(parking);
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation savedReservation = reservationRepository.save(reservation);
        return convertToDto(savedReservation);
    }

    public Optional<ReservationDto> updateReservation(UUID id, ReservationDto reservationDto) {
        return reservationRepository.findById(id)
                .map(existingReservation -> {
                    updateReservationFromDto(existingReservation, reservationDto);
                    Reservation updatedReservation = reservationRepository.save(existingReservation);
                    return convertToDto(updatedReservation);
                });
    }

    public boolean cancelReservation(UUID id) {
        return reservationRepository.findById(id)
                .map(reservation -> {
                    reservation.setStatus(ReservationStatus.CANCELLED);
                    reservationRepository.save(reservation);
                    return true;
                })
                .orElse(false);
    }

    public boolean confirmReservation(UUID id) {
        return reservationRepository.findById(id)
                .map(reservation -> {
                    reservation.setStatus(ReservationStatus.CONFIRMED);
                    reservationRepository.save(reservation);
                    return true;
                })
                .orElse(false);
    }

    public boolean completeReservation(UUID id) {
        return reservationRepository.findById(id)
                .map(reservation -> {
                    reservation.setStatus(ReservationStatus.COMPLETED);
                    reservationRepository.save(reservation);
                    return true;
                })
                .orElse(false);
    }

    public boolean deleteReservation(UUID id) {
        if (reservationRepository.existsById(id)) {
            reservationRepository.deleteById(id);
            return true;
        }
        return false;
    }

    private ReservationDto convertToDto(Reservation reservation) {
        ReservationDto dto = new ReservationDto();
        dto.setId(reservation.getId());
        dto.setUserId(reservation.getUser().getId());
        dto.setParkingId(reservation.getParking().getId());
        dto.setStartTime(reservation.getStartTime());
        dto.setEndTime(reservation.getEndTime());
        dto.setTotalPrice(reservation.getTotalAmount());
        dto.setStatus(reservation.getStatus());
        dto.setCreatedAt(reservation.getCreatedAt());
        dto.setUpdatedAt(reservation.getUpdatedAt());
        
        // Información adicional del usuario y parking
        dto.setUserName(reservation.getUser().getName());
        dto.setUserEmail(reservation.getUser().getEmail());
        dto.setParkingName(reservation.getParking().getName());
        dto.setParkingAddress(reservation.getParking().getAddress());
        
        return dto;
    }

    private Reservation convertToEntity(ReservationDto dto) {
        Reservation reservation = new Reservation();
        reservation.setStartTime(dto.getStartTime());
        reservation.setEndTime(dto.getEndTime());
        reservation.setTotalAmount(dto.getTotalPrice());
        reservation.setStatus(dto.getStatus());
        return reservation;
    }

    private void updateReservationFromDto(Reservation reservation, ReservationDto dto) {
        if (dto.getStartTime() != null) {
            reservation.setStartTime(dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            reservation.setEndTime(dto.getEndTime());
        }
        if (dto.getTotalPrice() != null) {
            reservation.setTotalAmount(dto.getTotalPrice());
        }
        if (dto.getStatus() != null) {
            reservation.setStatus(dto.getStatus());
        }
    }
}
