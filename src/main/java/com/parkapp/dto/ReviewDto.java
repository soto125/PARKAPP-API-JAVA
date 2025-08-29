package com.parkapp.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class ReviewDto {
    
    private UUID id;
    private UUID userId;
    private UUID parkingId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Información adicional para la UI
    private String userName;
    private String userEmail;
    private String parkingName;
    private String parkingAddress;

    // Constructores
    public ReviewDto() {}

    public ReviewDto(UUID id, UUID userId, UUID parkingId, Integer rating, String comment) {
        this.id = id;
        this.userId = userId;
        this.parkingId = parkingId;
        this.rating = rating;
        this.comment = comment;
    }

    // Getters y Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getParkingId() {
        return parkingId;
    }

    public void setParkingId(UUID parkingId) {
        this.parkingId = parkingId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getParkingName() {
        return parkingName;
    }

    public void setParkingName(String parkingName) {
        this.parkingName = parkingName;
    }

    public String getParkingAddress() {
        return parkingAddress;
    }

    public void setParkingAddress(String parkingAddress) {
        this.parkingAddress = parkingAddress;
    }

    @Override
    public String toString() {
        return "ReviewDto{" +
                "id=" + id +
                ", userId=" + userId +
                ", parkingId=" + parkingId +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                ", userName='" + userName + '\'' +
                ", parkingName='" + parkingName + '\'' +
                '}';
    }
}
