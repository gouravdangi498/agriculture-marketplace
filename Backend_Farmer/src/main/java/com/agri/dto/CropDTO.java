package com.agri.dto;

import com.agri.entity.Crop;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

public class CropDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateCropRequest {
        @NotBlank(message = "Crop name is required")
        private String cropName;

        private Crop.CropCategory category;

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        private Double quantity;

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        private Double pricePerQuintal;

        private Double minimumPrice;
        private Double maximumPrice;
        private Crop.QualityGrade qualityGrade;
        private String description;
        private String imageUrl;
        private LocalDateTime harvestDate;
        private LocalDateTime expiryDate;
        private String location;
        private Boolean isOrganic;
        private Boolean isNegotiable;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateCropRequest {
        private String cropName;
        private Crop.CropCategory category;
        private Double quantity;
        private Double pricePerQuintal;
        private Double minimumPrice;
        private Double maximumPrice;
        private Crop.QualityGrade qualityGrade;
        private String description;
        private String imageUrl;
        private LocalDateTime harvestDate;
        private LocalDateTime expiryDate;
        private String location;
        private Boolean isOrganic;
        private Boolean isNegotiable;
        private Crop.CropStatus status;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CropResponse {
        private Long id;
        private String cropName;
        private Crop.CropCategory category;
        private Double quantity;
        private Double availableQuantity;
        private Double pricePerQuintal;
        private Double minimumPrice;
        private Double maximumPrice;
        private Crop.QualityGrade qualityGrade;
        private String description;
        private String imageUrl;
        private LocalDateTime harvestDate;
        private LocalDateTime expiryDate;
        private Crop.CropStatus status;
        private String location;
        private Boolean isOrganic;
        private Boolean isNegotiable;
        private Integer viewCount;
        private LocalDateTime createdAt;

        // Farmer Info
        private Long farmerId;        // ← Farmer entity ID (existing)
        private Long farmerUserId;    // ✅ ADD THIS - User entity ID (for chat)
        private String farmerName;
        private String farmerPhone;
        private String farmerVillage;
        private Double farmerRating;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CropSearchRequest {
        private String cropName;
        private Crop.CropCategory category;
        private Double minPrice;
        private Double maxPrice;
        private String location;
        private Boolean isOrganic;
        private Crop.QualityGrade qualityGrade;
        private String sortBy; // price, date, quantity
        private String sortOrder; // asc, desc
        private Integer page;
        private Integer size;
    }
}