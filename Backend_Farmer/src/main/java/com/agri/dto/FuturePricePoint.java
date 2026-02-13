package com.agri.dto;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FuturePricePoint {
    private String date;
    private Double predictedPrice;
    private Double lowerBound;
    private Double upperBound;
}