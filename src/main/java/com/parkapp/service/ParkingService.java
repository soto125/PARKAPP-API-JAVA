package com.parkapp.service;

import com.parkapp.dto.ParkingDto;
import com.parkapp.entity.Parking;
import com.parkapp.entity.User;
import com.parkapp.repository.ParkingRepository;
import com.parkapp.repository.ReviewRepository;
import com.parkapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ParkingService {

    @Autowired
    private ParkingRepository parkingRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Obtener todos los estacionamientos activos
     */
    @Transactional(readOnly = true)
    public List<ParkingDto> getAllActiveParkings() {
        List<Parking> parkings = parkingRepository.findByIsActiveTrue();
        return parkings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Obtener estacionamiento por ID
     */
    @Transactional(readOnly = true)
    public Optional<ParkingDto> getParkingById(UUID id) {
        return parkingRepository.findById(id)
                .map(this::convertToDto);
    }

    /**
     * Buscar estacionamientos por nombre
     */
    @Transactional(readOnly = true)
    public List<ParkingDto> searchParkingsByName(String name) {
        List<Parking> parkings = parkingRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(name);
        return parkings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Buscar estacionamientos por ubicación
     */
    @Transactional(readOnly = true)
    public List<ParkingDto> findParkingsNearLocation(BigDecimal latitude, BigDecimal longitude, double radiusKm) {
        List<Parking> parkings = parkingRepository.findByLocationWithinRadius(latitude, longitude, radiusKm);
        return parkings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Buscar estacionamientos por rango de precios
     */
    @Transactional(readOnly = true)
    public List<ParkingDto> findParkingsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        List<Parking> parkings = parkingRepository.findByPriceRange(minPrice, maxPrice);
        return parkings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Obtener estacionamientos con espacios disponibles
     */
    @Transactional(readOnly = true)
    public List<ParkingDto> findParkingsWithAvailableSpaces() {
        List<Parking> parkings = parkingRepository.findWithAvailableSpaces();
        return parkings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Obtener estacionamientos de un propietario
     */
    @Transactional(readOnly = true)
    public List<ParkingDto> getParkingsByOwner(UUID ownerId) {
        Optional<User> owner = userRepository.findById(ownerId);
        if (owner.isPresent()) {
            List<Parking> parkings = parkingRepository.findByOwnerAndIsActiveTrue(owner.get());
            return parkings.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * Buscar estacionamientos con filtros combinados
     */
    @Transactional(readOnly = true)
    public List<ParkingDto> searchParkingsWithFilters(String name, String address, 
                                                     BigDecimal minPrice, BigDecimal maxPrice, 
                                                     boolean hasAvailableSpaces) {
        List<Parking> parkings = parkingRepository.findWithFilters(name, address, minPrice, maxPrice, hasAvailableSpaces);
        return parkings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Crear nuevo estacionamiento
     */
    public ParkingDto createParking(ParkingDto parkingDto, UUID ownerId) {
        Optional<User> owner = userRepository.findById(ownerId);
        if (owner.isEmpty()) {
            throw new RuntimeException("Owner not found with id: " + ownerId);
        }

        // Map predefined location names to coordinates if provided
        if (parkingDto.getLocationName() != null) {
            String key = parkingDto.getLocationName().trim().toLowerCase();
            // Medellín metro area fixed coordinates
            HashMap<String, BigDecimal[]> coords = new HashMap<>();
            coords.put("el poblado", new BigDecimal[]{ new BigDecimal("6.227259"), new BigDecimal("-75.57197") });
            coords.put("laureles", new BigDecimal[]{ new BigDecimal("6.2419995"), new BigDecimal("-75.5958328") });
            coords.put("envigado", new BigDecimal[]{ new BigDecimal("6.17591"), new BigDecimal("-75.59174") });
            coords.put("itagüí", new BigDecimal[]{ new BigDecimal("6.18461"), new BigDecimal("-75.59913") });
            coords.put("itagui", new BigDecimal[]{ new BigDecimal("6.18461"), new BigDecimal("-75.59913") });
            coords.put("sabaneta", new BigDecimal[]{ new BigDecimal("6.15153"), new BigDecimal("-75.61657") });
            coords.put("bello", new BigDecimal[]{ new BigDecimal("6.33732"), new BigDecimal("-75.55795") });
            coords.put("caldas", new BigDecimal[]{ new BigDecimal("6.09106"), new BigDecimal("-75.63569") });

            BigDecimal[] found = coords.get(key);
            if (found != null) {
                parkingDto.setLatitude(found[0]);
                parkingDto.setLongitude(found[1]);
            }
        }

        Parking parking = new Parking();
        parking.setName(parkingDto.getName());
        parking.setDescription(parkingDto.getDescription());
        parking.setAddress(parkingDto.getAddress());
        parking.setLatitude(parkingDto.getLatitude());
        parking.setLongitude(parkingDto.getLongitude());
        parking.setPricePerHour(parkingDto.getPricePerHour());
        parking.setTotalSpaces(parkingDto.getTotalSpaces());
        parking.setAvailableSpaces(parkingDto.getTotalSpaces()); // Inicialmente todos disponibles
        parking.setOpeningTime(parkingDto.getOpeningTime());
        parking.setClosingTime(parkingDto.getClosingTime());
        parking.setImageUrl(parkingDto.getImageUrl());
        parking.setOwner(owner.get());

        Parking savedParking = parkingRepository.save(parking);
        return convertToDto(savedParking);
    }

    /**
     * Actualizar estacionamiento
     */
    public Optional<ParkingDto> updateParking(UUID id, ParkingDto parkingDto) {
        return parkingRepository.findById(id)
                .map(parking -> {
                    parking.setName(parkingDto.getName());
                    parking.setDescription(parkingDto.getDescription());
                    parking.setAddress(parkingDto.getAddress());
                    parking.setLatitude(parkingDto.getLatitude());
                    parking.setLongitude(parkingDto.getLongitude());
                    parking.setPricePerHour(parkingDto.getPricePerHour());
                    parking.setTotalSpaces(parkingDto.getTotalSpaces());
                    parking.setOpeningTime(parkingDto.getOpeningTime());
                    parking.setClosingTime(parkingDto.getClosingTime());
                    parking.setImageUrl(parkingDto.getImageUrl());
                    
                    Parking updatedParking = parkingRepository.save(parking);
                    return convertToDto(updatedParking);
                });
    }

    /**
     * Desactivar estacionamiento
     */
    public boolean deactivateParking(UUID id) {
        return parkingRepository.findById(id)
                .map(parking -> {
                    parking.setIsActive(false);
                    parkingRepository.save(parking);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Convertir entidad a DTO
     */
    private ParkingDto convertToDto(Parking parking) {
        ParkingDto dto = new ParkingDto(parking);
        
        // Calcular calificación promedio y total de reseñas
        Double averageRating = reviewRepository.calculateAverageRatingByParking(parking);
        Long totalReviews = reviewRepository.countByParking(parking);
        
        dto.setAverageRating(averageRating);
        dto.setTotalReviews(totalReviews.intValue());
        
        return dto;
    }
}
