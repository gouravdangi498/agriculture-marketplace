package com.agri.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceHistoryDTO {
    private String date;
    private Double price;
    private Double minPrice;
    private Double maxPrice;
}