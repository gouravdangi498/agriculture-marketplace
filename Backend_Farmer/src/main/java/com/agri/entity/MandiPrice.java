package com.agri.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mandi_prices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MandiPrice {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String cropName;
    
    @Column(nullable = false)
    private String mandiName;
    
    private String state;
    
    private String district;
    
    @Column(nullable = false)
    private Double minimumPrice;
    
    @Column(nullable = false)
    private Double maximumPrice;
    
    @Column(nullable = false)
    private Double modalPrice; // Most common price
    
    private LocalDate priceDate;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}