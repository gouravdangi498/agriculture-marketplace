package com.agri.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MandiComparisonDTO {
    private String mandiName;
    private String state;
    private String district;
    private Double modalPrice;
    private Double minimumPrice;
    private Double maximumPrice;
    private String demandLevel;
    private Double priceChange;
}