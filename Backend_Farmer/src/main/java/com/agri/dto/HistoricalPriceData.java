package com.agri.dto;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoricalPriceData {
    private String date;
    private Double price;
    private Double minPrice;
    private Double maxPrice;
}