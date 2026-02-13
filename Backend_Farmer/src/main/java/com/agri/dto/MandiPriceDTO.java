package com.agri.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MandiPriceDTO {
    private Long id;
    private String cropName;
    private String mandiName;
    private String state;
    private String district;
    private Double minimumPrice;
    private Double maximumPrice;
    private Double modalPrice;
    private String priceDate;
    private Double priceChange;      // Calculated field
    private String demandLevel;      // Calculated based on price
}