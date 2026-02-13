package com.agri.dto;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIPredictionResponse {
    private boolean success;
    private String message;
    private List<FuturePricePoint> predictions;
    private Double confidence;
    private String trend;
}