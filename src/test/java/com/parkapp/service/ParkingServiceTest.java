package com.parkapp.service;

import com.parkapp.dto.ParkingDto;
import com.parkapp.dto.UserDto;
import com.parkapp.entity.Parking;
import com.parkapp.entity.User;
import com.parkapp.repository.ParkingRepository;
import com.parkapp.repository.ReviewRepository;
import com.parkapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {

    @Mock
    private ParkingRepository parkingRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ParkingService parkingService;

    private Parking testParking;
    private User testOwner;
    private ParkingDto testParkingDto;

    @BeforeEach
    void setUp() {
        testOwner = new User();
        testOwner.setId(UUID.randomUUID());
        testOwner.setEmail("owner@example.com");
        testOwner.setName("Owner User");
        testOwner.setPhone("+57 300 1234567");
        testOwner.setPasswordHash("hashed_password");
        testOwner.setUserType(User.UserType.OWNER);
        testOwner.setIsActive(true);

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
        testParking.setOwner(testOwner);

        testParkingDto = new ParkingDto();
        testParkingDto.setId(testParking.getId());
        testParkingDto.setName(testParking.getName());
        testParkingDto.setDescription(testParking.getDescription());
        testParkingDto.setAddress(testParking.getAddress());
        testParkingDto.setLatitude(testParking.getLatitude());
        testParkingDto.setLongitude(testParking.getLongitude());
        testParkingDto.setPricePerHour(testParking.getPricePerHour());
        testParkingDto.setTotalSpaces(testParking.getTotalSpaces());
        testParkingDto.setAvailableSpaces(testParking.getAvailableSpaces());
        testParkingDto.setOpeningTime(testParking.getOpeningTime());
        testParkingDto.setClosingTime(testParking.getClosingTime());
        testParkingDto.setIsActive(testParking.getIsActive());
        
        UserDto ownerDto = new UserDto();
        ownerDto.setId(testOwner.getId());
        ownerDto.setName(testOwner.getName());
        ownerDto.setEmail(testOwner.getEmail());
        testParkingDto.setOwner(ownerDto);
    }

    @Test
    void testGetAllActiveParkings() {
        // Given
        when(parkingRepository.findByIsActiveTrue()).thenReturn(Arrays.asList(testParking));

        // When
        List<ParkingDto> result = parkingService.getAllActiveParkings();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testParking.getName(), result.get(0).getName());
        verify(parkingRepository).findByIsActiveTrue();
    }

    @Test
    void testGetParkingById_Success() {
        // Given
        when(parkingRepository.findById(testParking.getId())).thenReturn(Optional.of(testParking));

        // When
        Optional<ParkingDto> result = parkingService.getParkingById(testParking.getId());

        // Then
        assertTrue(result.isPresent());
        assertEquals(testParking.getName(), result.get().getName());
        assertEquals(testParking.getAddress(), result.get().getAddress());
        verify(parkingRepository).findById(testParking.getId());
    }

    @Test
    void testGetParkingById_NotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(parkingRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When
        Optional<ParkingDto> result = parkingService.getParkingById(nonExistentId);

        // Then
        assertFalse(result.isPresent());
        verify(parkingRepository).findById(nonExistentId);
    }

    @Test
    void testCreateParking_Success() {
        // Given
        when(userRepository.findById(testOwner.getId())).thenReturn(Optional.of(testOwner));
        when(parkingRepository.save(any(Parking.class))).thenReturn(testParking);

        // When
        ParkingDto result = parkingService.createParking(testParkingDto, testOwner.getId());

        // Then
        assertNotNull(result);
        assertEquals(testParkingDto.getName(), result.getName());
        verify(userRepository).findById(testOwner.getId());
        verify(parkingRepository).save(any(Parking.class));
    }

    @Test
    void testCreateParking_OwnerNotFound() {
        // Given
        UUID nonExistentOwnerId = UUID.randomUUID();
        when(userRepository.findById(nonExistentOwnerId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            parkingService.createParking(testParkingDto, nonExistentOwnerId);
        });
        verify(userRepository).findById(nonExistentOwnerId);
        verify(parkingRepository, never()).save(any(Parking.class));
    }

    @Test
    void testUpdateParking_Success() {
        // Given
        when(parkingRepository.findById(testParking.getId())).thenReturn(Optional.of(testParking));
        when(parkingRepository.save(any(Parking.class))).thenReturn(testParking);

        ParkingDto updateDto = new ParkingDto();
        updateDto.setName("Updated Parking");
        updateDto.setDescription("Updated Description");

        // When
        Optional<ParkingDto> result = parkingService.updateParking(testParking.getId(), updateDto);

        // Then
        assertTrue(result.isPresent());
        verify(parkingRepository).findById(testParking.getId());
        verify(parkingRepository).save(any(Parking.class));
    }

    @Test
    void testGetParkingsByOwner() {
        // Given
        when(userRepository.findById(testOwner.getId())).thenReturn(Optional.of(testOwner));
        when(parkingRepository.findByOwnerAndIsActiveTrue(testOwner)).thenReturn(Arrays.asList(testParking));

        // When
        List<ParkingDto> result = parkingService.getParkingsByOwner(testOwner.getId());

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testParking.getName(), result.get(0).getName());
        verify(userRepository).findById(testOwner.getId());
        verify(parkingRepository).findByOwnerAndIsActiveTrue(testOwner);
    }

    @Test
    void testSearchParkingsByName() {
        // Given
        String searchName = "Test";
        when(parkingRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(searchName))
                .thenReturn(Arrays.asList(testParking));

        // When
        List<ParkingDto> result = parkingService.searchParkingsByName(searchName);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testParking.getName(), result.get(0).getName());
        verify(parkingRepository).findByNameContainingIgnoreCaseAndIsActiveTrue(searchName);
    }

    @Test
    void testSearchParkingsWithFilters() {
        // Given
        String name = "Test";
        String address = "Address";
        BigDecimal minPrice = BigDecimal.valueOf(1000);
        BigDecimal maxPrice = BigDecimal.valueOf(10000);
        boolean hasAvailableSpaces = true;
        
        when(parkingRepository.findWithFilters(name, address, minPrice, maxPrice, hasAvailableSpaces))
                .thenReturn(Arrays.asList(testParking));
        when(reviewRepository.calculateAverageRatingByParking(testParking)).thenReturn(4.5);
        when(reviewRepository.countByParking(testParking)).thenReturn(10L);

        // When
        List<ParkingDto> result = parkingService.searchParkingsWithFilters(name, address, minPrice, maxPrice, hasAvailableSpaces);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testParking.getName(), result.get(0).getName());
        verify(parkingRepository).findWithFilters(name, address, minPrice, maxPrice, hasAvailableSpaces);
    }

    @Test
    void testDeactivateParking_Success() {
        // Given
        when(parkingRepository.findById(testParking.getId())).thenReturn(Optional.of(testParking));
        when(parkingRepository.save(any(Parking.class))).thenReturn(testParking);

        // When
        boolean result = parkingService.deactivateParking(testParking.getId());

        // Then
        assertTrue(result);
        verify(parkingRepository).findById(testParking.getId());
        verify(parkingRepository).save(any(Parking.class));
    }

    @Test
    void testDeactivateParking_NotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(parkingRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When
        boolean result = parkingService.deactivateParking(nonExistentId);

        // Then
        assertFalse(result);
        verify(parkingRepository).findById(nonExistentId);
        verify(parkingRepository, never()).save(any(Parking.class));
    }
}
