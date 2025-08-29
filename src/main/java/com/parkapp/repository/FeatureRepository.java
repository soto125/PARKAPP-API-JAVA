package com.parkapp.repository;

import com.parkapp.entity.Feature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FeatureRepository extends JpaRepository<Feature, UUID> {

    /**
     * Buscar feature por nombre
     */
    Optional<Feature> findByName(String name);

    /**
     * Verificar si existe una feature con el nombre dado
     */
    boolean existsByName(String name);

    /**
     * Buscar features activas
     */
    List<Feature> findByIsActiveTrue();

    /**
     * Buscar features por nombre que contenga el texto (case insensitive)
     */
    @Query("SELECT f FROM Feature f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :name, '%')) AND f.isActive = true")
    List<Feature> findByNameContainingIgnoreCaseAndIsActiveTrue(@Param("name") String name);

    /**
     * Buscar features ordenadas por nombre
     */
    @Query("SELECT f FROM Feature f WHERE f.isActive = true ORDER BY f.name ASC")
    List<Feature> findAllActiveOrderByName();

    /**
     * Contar features activas
     */
    long countByIsActiveTrue();
}
