package com.parkapp.service;

import com.parkapp.dto.ReservationDto;
import com.parkapp.entity.Parking;
import com.parkapp.entity.Reservation;
import com.parkapp.entity.User;
import com.parkapp.repository.ParkingRepository;
import com.parkapp.repository.ReservationRepository;
import com.parkapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ParkingRepository parkingRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Reservation testReservation;
    private User testUser;
    private Parking testParking;
    private ReservationDto testReservationDto;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setEmail("user@example.com");
        testUser.setName("Test User");
        testUser.setUserType(User.UserType.USER);
        testUser.setIsActive(true);

        User owner = new User();
        owner.setId(UUID.randomUUID());
        owner.setEmail("owner@example.com");
        owner.setName("Owner User");
        owner.setUserType(User.UserType.OWNER);

        testParking = new Parking();
        testParking.setId(UUID.randomUUID());
        testParking.setName("Test Parking");
        testParking.setDescription("Test Description");
        testParking.setAddress("Test Address");
        testParking.setLatitude(BigDecimal.valueOf(4.6097));
        testParking.setLongitude(BigDecimal.valueOf(-74.0817));
        testParking.setPricePerHour(BigDecimal.valueOf(5000));
        testParking.setTotalSpaces(100);
        testParking.setAvailableSpaces(50);
        testParking.setOpeningTime(LocalTime.of(6, 0));
        testParking.setClosingTime(LocalTime.of(22, 0));
        testParking.setIsActive(true);
        testParking.setOwner(owner);

        testReservation = new Reservation();
        testReservation.setId(UUID.randomUUID());
        testReservation.setUser(testUser);
        testReservation.setParking(testParking);
        testReservation.setStartTime(LocalDateTime.now().plusHours(1));
        testReservation.setEndTime(LocalDateTime.now().plusHours(3));
        testReservation.setTotalAmount(BigDecimal.valueOf(10000));
        testReservation.setStatus(Reservation.ReservationStatus.CONFIRMED);

        testReservationDto = new ReservationDto();
        testReservationDto.setId(testReservation.getId());
        testReservationDto.setUserId(testUser.getId());
        testReservationDto.setParkingId(testParking.getId());
        testReservationDto.setStartTime(testReservation.getStartTime());
        testReservationDto.setEndTime(testReservation.getEndTime());
        testReservationDto.setTotalPrice(testReservation.getTotalAmount());
        testReservationDto.setStatus(testReservation.getStatus());
    }

    @Test
    void testGetReservationsByUser() {
        // Given
        when(reservationRepository.findByUserId(testUser.getId())).thenReturn(Arrays.asList(testReservation));

        // When
        List<ReservationDto> result = reservationService.getReservationsByUser(testUser.getId());

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testReservation.getId(), result.get(0).getId());
        verify(reservationRepository).findByUserId(testUser.getId());
    }

    @Test
    void testGetReservationById_Success() {
        // Given
        when(reservationRepository.findById(testReservation.getId())).thenReturn(Optional.of(testReservation));

        // When
        Optional<ReservationDto> result = reservationService.getReservationById(testReservation.getId());

        // Then
        assertTrue(result.isPresent());
        assertEquals(testReservation.getId(), result.get().getId());
        assertEquals(testReservation.getTotalAmount(), result.get().getTotalPrice());
        verify(reservationRepository).findById(testReservation.getId());
    }

    @Test
    void testGetReservationById_NotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(reservationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When
        Optional<ReservationDto> result = reservationService.getReservationById(nonExistentId);

        // Then
        assertFalse(result.isPresent());
        verify(reservationRepository).findById(nonExistentId);
    }

    @Test
    void testGetReservationsByParking() {
        // Given
        when(reservationRepository.findByParkingId(testParking.getId())).thenReturn(Arrays.asList(testReservation));

        // When
        List<ReservationDto> result = reservationService.getReservationsByParking(testParking.getId());

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testReservation.getId(), result.get(0).getId());
        verify(reservationRepository).findByParkingId(testParking.getId());
    }

    @Test
    void testGetReservationsByStatus() {
        // Given
        when(reservationRepository.findByStatus(Reservation.ReservationStatus.CONFIRMED))
                .thenReturn(Arrays.asList(testReservation));

        // When
        List<ReservationDto> result = reservationService.getReservationsByStatus(Reservation.ReservationStatus.CONFIRMED);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testReservation.getId(), result.get(0).getId());
        verify(reservationRepository).findByStatus(Reservation.ReservationStatus.CONFIRMED);
    }

    @Test
    void testGetActiveReservations() {
        // Given
        when(reservationRepository.findByStatus(Reservation.ReservationStatus.CONFIRMED))
                .thenReturn(Arrays.asList(testReservation));

        // When
        List<ReservationDto> result = reservationService.getActiveReservations();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testReservation.getId(), result.get(0).getId());
        verify(reservationRepository).findByStatus(Reservation.ReservationStatus.CONFIRMED);
    }

    @Test
    void testCheckAvailability_Available() {
        // Given
        when(parkingRepository.findById(testParking.getId())).thenReturn(Optional.of(testParking));
        when(reservationRepository.findOverlappingReservations(
                eq(testParking), 
                eq(testReservationDto.getStartTime()), 
                eq(testReservationDto.getEndTime())))
                .thenReturn(Arrays.asList());

        // When
        boolean result = reservationService.checkAvailability(
                testParking.getId(), 
                testReservationDto.getStartTime(), 
                testReservationDto.getEndTime());

        // Then
        assertTrue(result);
        verify(parkingRepository).findById(testParking.getId());
        verify(reservationRepository).findOverlappingReservations(
                eq(testParking), 
                eq(testReservationDto.getStartTime()), 
                eq(testReservationDto.getEndTime()));
    }

    @Test
    void testCheckAvailability_NotAvailable() {
        // Given
        when(parkingRepository.findById(testParking.getId())).thenReturn(Optional.of(testParking));
        when(reservationRepository.findOverlappingReservations(
                eq(testParking), 
                eq(testReservationDto.getStartTime()), 
                eq(testReservationDto.getEndTime())))
                .thenReturn(Arrays.asList(testReservation));

        // When
        boolean result = reservationService.checkAvailability(
                testParking.getId(), 
                testReservationDto.getStartTime(), 
                testReservationDto.getEndTime());

        // Then
        assertFalse(result);
        verify(parkingRepository).findById(testParking.getId());
        verify(reservationRepository).findOverlappingReservations(
                eq(testParking), 
                eq(testReservationDto.getStartTime()), 
                eq(testReservationDto.getEndTime()));
    }

    @Test
    void testCreateReservation_Success() {
        // Given
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(parkingRepository.findById(testParking.getId())).thenReturn(Optional.of(testParking));
        when(reservationRepository.findOverlappingReservations(
                eq(testParking), 
                eq(testReservationDto.getStartTime()), 
                eq(testReservationDto.getEndTime())))
                .thenReturn(Arrays.asList());
        when(reservationRepository.save(any(Reservation.class))).thenReturn(testReservation);

        // When
        ReservationDto result = reservationService.createReservation(testReservationDto);

        // Then
        assertNotNull(result);
        assertEquals(testReservation.getId(), result.getId());
        verify(userRepository).findById(testUser.getId());
        verify(parkingRepository).findById(testParking.getId());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void testCreateReservation_UserNotFound() {
        // Given
        UUID nonExistentUserId = UUID.randomUUID();
        testReservationDto.setUserId(nonExistentUserId);
        when(userRepository.findById(nonExistentUserId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            reservationService.createReservation(testReservationDto);
        });
        verify(userRepository).findById(nonExistentUserId);
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testCreateReservation_ParkingNotFound() {
        // Given
        UUID nonExistentParkingId = UUID.randomUUID();
        testReservationDto.setParkingId(nonExistentParkingId);
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(parkingRepository.findById(nonExistentParkingId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            reservationService.createReservation(testReservationDto);
        });
        verify(userRepository).findById(testUser.getId());
        verify(parkingRepository).findById(nonExistentParkingId);
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testCreateReservation_NotAvailable() {
        // Given
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(parkingRepository.findById(testParking.getId())).thenReturn(Optional.of(testParking));
        when(reservationRepository.findOverlappingReservations(
                eq(testParking), 
                eq(testReservationDto.getStartTime()), 
                eq(testReservationDto.getEndTime())))
                .thenReturn(Arrays.asList(testReservation));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            reservationService.createReservation(testReservationDto);
        });
        verify(userRepository).findById(testUser.getId());
        verify(parkingRepository).findById(testParking.getId());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testUpdateReservation_Success() {
        // Given
        when(reservationRepository.findById(testReservation.getId())).thenReturn(Optional.of(testReservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(testReservation);

        ReservationDto updateDto = new ReservationDto();
        updateDto.setStatus(Reservation.ReservationStatus.CANCELLED);

        // When
        Optional<ReservationDto> result = reservationService.updateReservation(testReservation.getId(), updateDto);

        // Then
        assertTrue(result.isPresent());
        verify(reservationRepository).findById(testReservation.getId());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void testGetReservationsByDateRange() {
        // Given
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);
        when(reservationRepository.findByDateRange(startDate, endDate))
                .thenReturn(Arrays.asList(testReservation));

        // When
        List<ReservationDto> result = reservationService.getReservationsByDateRange(startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testReservation.getId(), result.get(0).getId());
        verify(reservationRepository).findByDateRange(startDate, endDate);
    }
}
