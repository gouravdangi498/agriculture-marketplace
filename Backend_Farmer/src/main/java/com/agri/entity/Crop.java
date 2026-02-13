package com.agri.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "crops")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Crop {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;
    
    @Column(nullable = false)
    private String cropName;
    
    @Enumerated(EnumType.STRING)
    private CropCategory category;
    
    @Column(nullable = false)
    private Double quantity; // in quintal
    
    private Double availableQuantity;
    
    @Column(nullable = false)
    private Double pricePerQuintal;
    
    private Double minimumPrice;
    
    private Double maximumPrice;
    
    @Enumerated(EnumType.STRING)
    private QualityGrade qualityGrade;
    
    @Column(length = 1000)
    private String description;
    
    private String imageUrl;
    
    private LocalDateTime harvestDate;
    
    private LocalDateTime expiryDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CropStatus status;
    
    private String location;
    
    private Boolean isOrganic;
    
    private Boolean isNegotiable;
    
    private Integer viewCount;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "crop", cascade = CascadeType.ALL)
    private List<Booking> bookings;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        availableQuantity = quantity;
        viewCount = 0;
        if (status == null) {
            status = CropStatus.AVAILABLE;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum CropCategory {
        GRAINS, VEGETABLES, FRUITS, PULSES, OILSEEDS, SPICES, CASH_CROPS, OTHER
    }
    
    public enum QualityGrade {
        A_GRADE, B_GRADE, C_GRADE, PREMIUM
    }
    
    public enum CropStatus {
        AVAILABLE, PARTIALLY_SOLD, SOLD_OUT, EXPIRED, INACTIVE
    }
}