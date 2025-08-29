package com.parkapp.repository;

import com.parkapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Buscar usuario por email
     */
    Optional<User> findByEmail(String email);

    /**
     * Verificar si existe un usuario con el email dado
     */
    boolean existsByEmail(String email);

    /**
     * Verificar si existe un usuario con el teléfono dado
     */
    boolean existsByPhone(String phone);

    /**
     * Buscar usuarios activos
     */
    List<User> findByIsActiveTrue();

    /**
     * Buscar usuarios por tipo
     */
    List<User> findByUserType(User.UserType userType);

    /**
     * Buscar usuarios activos por tipo
     */
    List<User> findByUserTypeAndIsActiveTrue(User.UserType userType);

    /**
     * Buscar usuarios por nombre que contenga el texto (case insensitive)
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%')) AND u.isActive = true")
    List<User> findByNameContainingIgnoreCaseAndIsActiveTrue(@Param("name") String name);

    /**
     * Buscar propietarios activos (usuarios con tipo OWNER)
     */
    @Query("SELECT u FROM User u WHERE u.userType = 'OWNER' AND u.isActive = true")
    List<User> findActiveOwners();

    /**
     * Contar usuarios por tipo
     */
    long countByUserType(User.UserType userType);

    /**
     * Contar usuarios activos
     */
    long countByIsActiveTrue();
}
