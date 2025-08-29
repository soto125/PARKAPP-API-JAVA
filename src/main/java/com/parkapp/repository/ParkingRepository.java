package com.parkapp.repository;

import com.parkapp.entity.Parking;
import com.parkapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface ParkingRepository extends JpaRepository<Parking, UUID> {

    /**
     * Buscar estacionamientos activos
     */
    List<Parking> findByIsActiveTrue();

    /**
     * Buscar estacionamientos por propietario
     */
    List<Parking> findByOwner(User owner);

    /**
     * Buscar estacionamientos activos por propietario
     */
    List<Parking> findByOwnerAndIsActiveTrue(User owner);

    /**
     * Buscar estacionamientos por propietario ID
     */
    List<Parking> findByOwnerId(UUID ownerId);

    /**
     * Buscar estacionamientos por nombre que contenga el texto (case insensitive)
     */
    @Query("SELECT p FROM Parking p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')) AND p.isActive = true")
    List<Parking> findByNameContainingIgnoreCaseAndIsActiveTrue(@Param("name") String name);

    /**
     * Buscar estacionamientos por rango de precios
     */
    @Query("SELECT p FROM Parking p WHERE p.pricePerHour BETWEEN :minPrice AND :maxPrice AND p.isActive = true ORDER BY p.pricePerHour ASC")
    List<Parking> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

    /**
     * Buscar estacionamientos con espacios disponibles
     */
    @Query("SELECT p FROM Parking p WHERE p.availableSpaces > 0 AND p.isActive = true")
    List<Parking> findWithAvailableSpaces();

    /**
     * Buscar estacionamientos por ubicación (dentro de un radio en km)
     * Usando la fórmula de Haversine aproximada para distancias cortas
     */
    @Query("SELECT p FROM Parking p WHERE " +
           "(6371 * acos(cos(radians(:lat)) * cos(radians(p.latitude)) * " +
           "cos(radians(p.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
           "sin(radians(p.latitude)))) < :radiusKm " +
           "AND p.isActive = true " +
           "ORDER BY (6371 * acos(cos(radians(:lat)) * cos(radians(p.latitude)) * " +
           "cos(radians(p.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
           "sin(radians(p.latitude))))")
    List<Parking> findByLocationWithinRadius(@Param("lat") BigDecimal latitude, 
                                            @Param("lng") BigDecimal longitude, 
                                            @Param("radiusKm") double radiusKm);

    /**
     * Buscar estacionamientos ordenados por precio (más baratos primero)
     */
    @Query("SELECT p FROM Parking p WHERE p.isActive = true ORDER BY p.pricePerHour ASC")
    List<Parking> findAllOrderByPriceAsc();

    /**
     * Buscar estacionamientos ordenados por espacios disponibles (más disponibles primero)
     */
    @Query("SELECT p FROM Parking p WHERE p.isActive = true ORDER BY p.availableSpaces DESC")
    List<Parking> findAllOrderByAvailableSpacesDesc();

    /**
     * Buscar estacionamientos por dirección que contenga el texto
     */
    @Query("SELECT p FROM Parking p WHERE LOWER(p.address) LIKE LOWER(CONCAT('%', :address, '%')) AND p.isActive = true")
    List<Parking> findByAddressContainingIgnoreCaseAndIsActiveTrue(@Param("address") String address);

    /**
     * Contar estacionamientos activos
     */
    long countByIsActiveTrue();

    /**
     * Contar estacionamientos por propietario
     */
    long countByOwner(User owner);

    /**
     * Buscar estacionamientos con filtros combinados
     */
    @Query("SELECT p FROM Parking p WHERE " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:address IS NULL OR LOWER(p.address) LIKE LOWER(CONCAT('%', :address, '%'))) AND " +
           "(:minPrice IS NULL OR p.pricePerHour >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.pricePerHour <= :maxPrice) AND " +
           "(:hasAvailableSpaces = false OR p.availableSpaces > 0) AND " +
           "p.isActive = true " +
           "ORDER BY p.name ASC")
    List<Parking> findWithFilters(@Param("name") String name,
                                @Param("address") String address,
                                @Param("minPrice") BigDecimal minPrice,
                                @Param("maxPrice") BigDecimal maxPrice,
                                @Param("hasAvailableSpaces") boolean hasAvailableSpaces);
}
