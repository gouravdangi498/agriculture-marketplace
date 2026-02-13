package com.agri.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NearbyMandiDTO {
    private String mandiName;
    private String state;
    private String district;
    private Double modalPrice;
    private Double minimumPrice;
    private Double maximumPrice;
    private String demandLevel;
}