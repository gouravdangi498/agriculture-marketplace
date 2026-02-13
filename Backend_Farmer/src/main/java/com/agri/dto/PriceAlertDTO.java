package com.agri.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceAlertDTO {
    private Long id;
    private String cropName;
    private Double targetPrice;
    private String condition;
    private String createdAt;
    private Boolean isActive;
}