package com.agri.dto;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIPredictionRequest {
    private String cropName;
    private List<HistoricalPriceData> historicalPrices;
    private Integer forecastDays;
    private WeatherData weatherData; // Optional
}