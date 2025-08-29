package com.parkapp.repository;

import com.parkapp.entity.Favorite;
import com.parkapp.entity.Parking;
import com.parkapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {
    List<Favorite> findByUser(User user);
    List<Favorite> findByUserId(UUID userId);
    Optional<Favorite> findByUserIdAndParkingId(UUID userId, UUID parkingId);
    long countByUserId(UUID userId);
    long countByParkingId(UUID parkingId);
}
