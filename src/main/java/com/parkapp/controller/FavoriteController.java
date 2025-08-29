package com.parkapp.controller;

import com.parkapp.entity.Favorite;
import com.parkapp.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "http://localhost:3000")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Favorite>> getFavoritesByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(favoriteService.getFavoritesByUser(userId));
    }

    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Long> countFavoritesByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(favoriteService.countFavoritesByUser(userId));
    }

    @GetMapping("/user/{userId}/parking/{parkingId}")
    public ResponseEntity<Map<String, Boolean>> isFavorite(@PathVariable UUID userId, @PathVariable UUID parkingId) {
        boolean fav = favoriteService.isFavorite(userId, parkingId);
        return ResponseEntity.ok(Map.of("favorite", fav));
    }

    @PostMapping
    public ResponseEntity<Favorite> addFavorite(@RequestParam UUID userId, @RequestParam UUID parkingId) {
        return ResponseEntity.ok(favoriteService.addFavorite(userId, parkingId));
    }

    @DeleteMapping
    public ResponseEntity<Void> removeFavorite(@RequestParam UUID userId, @RequestParam UUID parkingId) {
        favoriteService.removeFavorite(userId, parkingId);
        return ResponseEntity.ok().build();
    }
}
