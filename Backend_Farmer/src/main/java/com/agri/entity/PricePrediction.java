package com.agri.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "price_predictions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricePrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cropName;

    @Column(nullable = false)
    private LocalDate predictionDate; // Date for which prediction is made

    @Column(nullable = false)
    private Double predictedPrice; // AI predicted price

    private Double actualPrice; // Actual price (for accuracy tracking)

    @Column(nullable = false)
    private Double confidence; // Model confidence (0-100)

    private String recommendation; // BUY, SELL, HOLD

    private Double currentPrice; // Current market price when prediction was made

    private Double priceChange; // Expected change %

    // Historical data used for prediction
    private String state;
    private String district;
    private String mandiName;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Model metadata
    private String modelVersion;
    private String predictionSource; // LSTM, ARIMA, etc.

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}