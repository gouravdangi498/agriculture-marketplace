package com.agri.dto;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricePredictionSummary {
    private String cropName;
    private Double currentPrice;
    private List<PricePredictionDTO> predictions;
    private String overallTrend; // UPWARD, DOWNWARD, STABLE
    private String recommendation;
    private String reason;
    private Double averagePredictedPrice;
    private Double highestPrice;
    private Double lowestPrice;
    private String bestSellingDate; // When to sell for maximum profit
    private Double potentialProfit; // Potential profit %
}