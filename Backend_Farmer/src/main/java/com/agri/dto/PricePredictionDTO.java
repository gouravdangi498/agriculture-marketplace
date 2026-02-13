package com.agri.dto;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricePredictionDTO {
    private Long id;
    private String cropName;
    private String predictionDate;
    private Double predictedPrice;
    private Double currentPrice;
    private Double priceChange; // Percentage change
    private Double confidence;
    private String recommendation; // BUY, SELL, HOLD
    private String modelVersion;
}