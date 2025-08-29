package com.parkapp.controller;

import com.parkapp.dto.ParkingDto;
import com.parkapp.service.ParkingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/parkings")
@CrossOrigin(origins = "http://localhost:3000")
public class ParkingController {

    @Autowired
    private ParkingService parkingService;

    /**
     * GET /api/parkings - Obtener todos los estacionamientos activos
     */
    @GetMapping
    public ResponseEntity<List<ParkingDto>> getAllParkings() {
        List<ParkingDto> parkings = parkingService.getAllActiveParkings();
        return ResponseEntity.ok(parkings);
    }

    /**
     * GET /api/parkings/{id} - Obtener estacionamiento por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ParkingDto> getParkingById(@PathVariable UUID id) {
        Optional<ParkingDto> parking = parkingService.getParkingById(id);
        return parking.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/parkings/search - Buscar estacionamientos por nombre
     */
    @GetMapping("/search")
    public ResponseEntity<List<ParkingDto>> searchParkings(@RequestParam String name) {
        List<ParkingDto> parkings = parkingService.searchParkingsByName(name);
        return ResponseEntity.ok(parkings);
    }

    /**
     * GET /api/parkings/nearby - Buscar estacionamientos por ubicación
     */
    @GetMapping("/nearby")
    public ResponseEntity<List<ParkingDto>> findNearbyParkings(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "5.0") double radius) {
        List<ParkingDto> parkings = parkingService.findParkingsNearLocation(latitude, longitude, radius);
        return ResponseEntity.ok(parkings);
    }

    /**
     * GET /api/parkings/price-range - Buscar estacionamientos por rango de precios
     */
    @GetMapping("/price-range")
    public ResponseEntity<List<ParkingDto>> findParkingsByPrice(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        List<ParkingDto> parkings = parkingService.findParkingsByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(parkings);
    }

    /**
     * GET /api/parkings/available - Obtener estacionamientos con espacios disponibles
     */
    @GetMapping("/available")
    public ResponseEntity<List<ParkingDto>> getAvailableParkings() {
        List<ParkingDto> parkings = parkingService.findParkingsWithAvailableSpaces();
        return ResponseEntity.ok(parkings);
    }

    /**
     * GET /api/parkings/owner/{ownerId} - Obtener estacionamientos de un propietario
     */
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<ParkingDto>> getParkingsByOwner(@PathVariable UUID ownerId) {
        List<ParkingDto> parkings = parkingService.getParkingsByOwner(ownerId);
        return ResponseEntity.ok(parkings);
    }

    /**
     * GET /api/parkings/filter - Buscar estacionamientos con filtros combinados
     */
    @GetMapping("/filter")
    public ResponseEntity<List<ParkingDto>> filterParkings(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "false") boolean hasAvailableSpaces) {
        List<ParkingDto> parkings = parkingService.searchParkingsWithFilters(
                name, address, minPrice, maxPrice, hasAvailableSpaces);
        return ResponseEntity.ok(parkings);
    }

    /**
     * POST /api/parkings - Crear nuevo estacionamiento
     */
    @PostMapping
    public ResponseEntity<?> createParking(
            @RequestBody ParkingDto parkingDto,
            @RequestParam UUID ownerId) {
        try {
            ParkingDto createdParking = parkingService.createParking(parkingDto, ownerId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdParking);
        } catch (RuntimeException e) {
            // Return error message to help clients diagnose issues (e.g., owner not found, invalid data)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * PUT /api/parkings/{id} - Actualizar estacionamiento
     */
    @PutMapping("/{id}")
    public ResponseEntity<ParkingDto> updateParking(
            @PathVariable UUID id,
            @RequestBody ParkingDto parkingDto) {
        Optional<ParkingDto> updatedParking = parkingService.updateParking(id, parkingDto);
        return updatedParking.map(ResponseEntity::ok)
                            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/parkings/{id} - Desactivar estacionamiento
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateParking(@PathVariable UUID id) {
        boolean deactivated = parkingService.deactivateParking(id);
        return deactivated ? ResponseEntity.noContent().build() 
                          : ResponseEntity.notFound().build();
    }
}
