package com.parkapp.service;

import com.parkapp.dto.ReviewDto;
import com.parkapp.entity.Review;
import com.parkapp.entity.User;
import com.parkapp.entity.Parking;
import com.parkapp.repository.ReviewRepository;
import com.parkapp.repository.UserRepository;
import com.parkapp.repository.ParkingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ParkingRepository parkingRepository;

    public List<ReviewDto> getAllReviews() {
        return reviewRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<ReviewDto> getReviewById(UUID id) {
        return reviewRepository.findById(id)
                .map(this::convertToDto);
    }

    public List<ReviewDto> getReviewsByUser(UUID userId) {
        return reviewRepository.findByUserId(userId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ReviewDto> getReviewsByParking(UUID parkingId) {
        return reviewRepository.findByParkingId(parkingId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ReviewDto> getReviewsByRating(Integer rating) {
        return reviewRepository.findByRating(rating).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ReviewDto> getReviewsByRatingGreaterThanEqual(Integer rating) {
        return reviewRepository.findByRatingRange(rating, 5).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Double getAverageRatingByParking(UUID parkingId) {
        Parking parking = parkingRepository.findById(parkingId)
                .orElseThrow(() -> new RuntimeException("Parking no encontrado"));
        return reviewRepository.calculateAverageRatingByParking(parking);
    }

    public Long getReviewCountByParking(UUID parkingId) {
        Parking parking = parkingRepository.findById(parkingId)
                .orElseThrow(() -> new RuntimeException("Parking no encontrado"));
        return reviewRepository.countByParking(parking);
    }

    public ReviewDto createReview(ReviewDto reviewDto) {
        // Verificar que el usuario existe
        User user = userRepository.findById(reviewDto.getUserId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar que el parking existe
        Parking parking = parkingRepository.findById(reviewDto.getParkingId())
                .orElseThrow(() -> new RuntimeException("Parking no encontrado"));

        // Verificar que el usuario no tenga ya una review para este parking
        if (reviewRepository.existsByUserAndParking(user, parking)) {
            throw new RuntimeException("El usuario ya tiene una reseña para este parking");
        }

        Review review = convertToEntity(reviewDto);
        review.setUser(user);
        review.setParking(parking);

        Review savedReview = reviewRepository.save(review);
        return convertToDto(savedReview);
    }

    public Optional<ReviewDto> updateReview(UUID id, ReviewDto reviewDto) {
        return reviewRepository.findById(id)
                .map(existingReview -> {
                    updateReviewFromDto(existingReview, reviewDto);
                    Review updatedReview = reviewRepository.save(existingReview);
                    return convertToDto(updatedReview);
                });
    }

    public boolean deleteReview(UUID id) {
        if (reviewRepository.existsById(id)) {
            reviewRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean userCanReview(UUID userId, UUID parkingId) {
        // El usuario puede hacer review si no tiene una review previa para este parking
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Parking parking = parkingRepository.findById(parkingId)
                .orElseThrow(() -> new RuntimeException("Parking no encontrado"));
        
        return !reviewRepository.existsByUserAndParking(user, parking);
    }

    private ReviewDto convertToDto(Review review) {
        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setUserId(review.getUser().getId());
        dto.setParkingId(review.getParking().getId());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setCreatedAt(review.getCreatedAt());
        // Review no tiene updatedAt, solo createdAt
        
        // Información adicional del usuario y parking
        dto.setUserName(review.getUser().getName());
        dto.setUserEmail(review.getUser().getEmail());
        dto.setParkingName(review.getParking().getName());
        dto.setParkingAddress(review.getParking().getAddress());
        
        return dto;
    }

    private Review convertToEntity(ReviewDto dto) {
        Review review = new Review();
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        return review;
    }

    private void updateReviewFromDto(Review review, ReviewDto dto) {
        if (dto.getRating() != null) {
            review.setRating(dto.getRating());
        }
        if (dto.getComment() != null) {
            review.setComment(dto.getComment());
        }
    }
}
