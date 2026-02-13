package com.agri.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricePredictionRequest {
    private String cropName;
    private Integer days; // Number of days to predict (default: 7)
    private String state;
    private String district;
}