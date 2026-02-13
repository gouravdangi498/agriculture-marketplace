package com.agri.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceAlertRequest {
    private String cropName;
    private Double targetPrice;
    private String condition;  // ABOVE or BELOW
}