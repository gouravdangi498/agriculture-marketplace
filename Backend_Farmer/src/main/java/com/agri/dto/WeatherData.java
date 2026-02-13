package com.agri.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class WeatherData {
    private String date;
    private Double temperature;
    private Double rainfall;
    private String season;
}