package com.parkapp.service;

import com.parkapp.entity.Favorite;
import com.parkapp.entity.Parking;
import com.parkapp.entity.User;
import com.parkapp.repository.FavoriteRepository;
import com.parkapp.repository.ParkingRepository;
import com.parkapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ParkingRepository parkingRepository;

    public List<Favorite> getFavoritesByUser(UUID userId) {
        return favoriteRepository.findByUserId(userId);
    }

    public long countFavoritesByUser(UUID userId) {
        return favoriteRepository.countByUserId(userId);
    }

    public boolean isFavorite(UUID userId, UUID parkingId) {
        return favoriteRepository.findByUserIdAndParkingId(userId, parkingId).isPresent();
    }

    public Favorite addFavorite(UUID userId, UUID parkingId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Parking parking = parkingRepository.findById(parkingId).orElseThrow(() -> new RuntimeException("Parking no encontrado"));
        return favoriteRepository.findByUserIdAndParkingId(userId, parkingId)
                .orElseGet(() -> {
                    Favorite f = new Favorite();
                    f.setUser(user);
                    f.setParking(parking);
                    return favoriteRepository.save(f);
                });
    }

    public void removeFavorite(UUID userId, UUID parkingId) {
        favoriteRepository.findByUserIdAndParkingId(userId, parkingId)
                .ifPresent(favoriteRepository::delete);
    }
}
