package com.parkapp.controller;

import com.parkapp.dto.ReviewDto;
import com.parkapp.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping
    public ResponseEntity<List<ReviewDto>> getAllReviews() {
        List<ReviewDto> reviews = reviewService.getAllReviews();
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewDto> getReviewById(@PathVariable UUID id) {
        return reviewService.getReviewById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReviewDto>> getReviewsByUser(@PathVariable UUID userId) {
        List<ReviewDto> reviews = reviewService.getReviewsByUser(userId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/parking/{parkingId}")
    public ResponseEntity<List<ReviewDto>> getReviewsByParking(@PathVariable UUID parkingId) {
        List<ReviewDto> reviews = reviewService.getReviewsByParking(parkingId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/rating/{rating}")
    public ResponseEntity<List<ReviewDto>> getReviewsByRating(@PathVariable Integer rating) {
        List<ReviewDto> reviews = reviewService.getReviewsByRating(rating);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/rating-gte/{rating}")
    public ResponseEntity<List<ReviewDto>> getReviewsByRatingGreaterThanEqual(@PathVariable Integer rating) {
        List<ReviewDto> reviews = reviewService.getReviewsByRatingGreaterThanEqual(rating);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/parking/{parkingId}/average-rating")
    public ResponseEntity<Double> getAverageRatingByParking(@PathVariable UUID parkingId) {
        Double averageRating = reviewService.getAverageRatingByParking(parkingId);
        return ResponseEntity.ok(averageRating != null ? averageRating : 0.0);
    }

    @GetMapping("/parking/{parkingId}/count")
    public ResponseEntity<Long> getReviewCountByParking(@PathVariable UUID parkingId) {
        Long count = reviewService.getReviewCountByParking(parkingId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/user/{userId}/can-review/{parkingId}")
    public ResponseEntity<Boolean> userCanReview(@PathVariable UUID userId, @PathVariable UUID parkingId) {
        boolean canReview = reviewService.userCanReview(userId, parkingId);
        return ResponseEntity.ok(canReview);
    }

    @PostMapping
    public ResponseEntity<ReviewDto> createReview(@RequestBody ReviewDto reviewDto) {
        try {
            ReviewDto createdReview = reviewService.createReview(reviewDto);
            return ResponseEntity.ok(createdReview);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewDto> updateReview(@PathVariable UUID id, @RequestBody ReviewDto reviewDto) {
        return reviewService.updateReview(id, reviewDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable UUID id) {
        if (reviewService.deleteReview(id)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
