package com.agri.service;

import com.agri.dto.*;
import com.agri.entity.*;
import com.agri.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MandiPriceService {

    @Autowired
    private MandiPriceRepository mandiPriceRepository;

    @Autowired
    private PriceAlertRepository priceAlertRepository;

    @Autowired
    private JwtService jwtService;

    // ============================================
    // GET TODAY'S PRICES
    // ============================================
    public List<MandiPriceDTO> getTodayPrices() {
        LocalDate today = LocalDate.now();
        List<MandiPrice> prices = mandiPriceRepository.findByPriceDate(today);

        // If no prices for today, get latest available prices
        if (prices.isEmpty()) {
            prices = mandiPriceRepository.findLatestPrices();
        }

        return prices.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ============================================
    // GET PRICE HISTORY FOR SPECIFIC CROP
    // ============================================
    public List<PriceHistoryDTO> getPriceHistory(String cropName, int days) {
        LocalDate startDate = LocalDate.now().minusDays(days);
        List<MandiPrice> history = mandiPriceRepository
                .findByCropNameAndPriceDateAfterOrderByPriceDateAsc(cropName, startDate);

        // Group by date and calculate average prices
        Map<LocalDate, DoubleSummaryStatistics> statsByDate = history.stream()
                .collect(Collectors.groupingBy(
                        MandiPrice::getPriceDate,
                        Collectors.summarizingDouble(MandiPrice::getModalPrice)
                ));

        // Also get min/max for each date
        Map<LocalDate, Double> minPriceByDate = history.stream()
                .collect(Collectors.groupingBy(
                        MandiPrice::getPriceDate,
                        Collectors.averagingDouble(MandiPrice::getMinimumPrice)
                ));

        Map<LocalDate, Double> maxPriceByDate = history.stream()
                .collect(Collectors.groupingBy(
                        MandiPrice::getPriceDate,
                        Collectors.averagingDouble(MandiPrice::getMaximumPrice)
                ));

        return statsByDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> PriceHistoryDTO.builder()
                        .date(entry.getKey().toString())
                        .price(Math.round(entry.getValue().getAverage() * 100.0) / 100.0)
                        .minPrice(Math.round(minPriceByDate.get(entry.getKey()) * 100.0) / 100.0)
                        .maxPrice(Math.round(maxPriceByDate.get(entry.getKey()) * 100.0) / 100.0)
                        .build())
                .collect(Collectors.toList());
    }

    // ============================================
    // GET NEARBY MANDIS (By State/District)
    // ============================================
    public List<NearbyMandiDTO> getNearbyMandis(Double latitude, Double longitude, int radiusKm) {
        // Since we don't have lat/long in our entity, we'll return all unique mandis
        // You can filter by state/district if needed

        List<MandiPrice> latestPrices = mandiPriceRepository.findLatestPrices();

        // Group by mandi name and get latest price for each
        Map<String, MandiPrice> latestByMandi = latestPrices.stream()
                .collect(Collectors.toMap(
                        MandiPrice::getMandiName,
                        price -> price,
                        (existing, replacement) -> existing // Keep first if duplicate
                ));

        return latestByMandi.values().stream()
                .map(this::convertToNearbyDTO)
                .collect(Collectors.toList());
    }

    // Overloaded method to get mandis by state
    public List<NearbyMandiDTO> getMandisByState(String state) {
        List<MandiPrice> prices = mandiPriceRepository.findByState(state);

        Map<String, MandiPrice> latestByMandi = prices.stream()
                .collect(Collectors.toMap(
                        MandiPrice::getMandiName,
                        price -> price,
                        (existing, replacement) ->
                                existing.getPriceDate().isAfter(replacement.getPriceDate()) ? existing : replacement
                ));

        return latestByMandi.values().stream()
                .map(this::convertToNearbyDTO)
                .collect(Collectors.toList());
    }

    // ============================================
    // COMPARE PRICES ACROSS MANDIS
    // ============================================
    public List<MandiComparisonDTO> comparePricesAcrossMandis(String cropName) {
        LocalDate today = LocalDate.now();
        List<MandiPrice> prices = mandiPriceRepository.findByCropNameAndPriceDate(cropName, today);

        // If no prices for today, try yesterday
        if (prices.isEmpty()) {
            prices = mandiPriceRepository.findByCropNameAndPriceDate(cropName, today.minusDays(1));
        }

        // If still empty, get all prices for this crop
        if (prices.isEmpty()) {
            prices = mandiPriceRepository.findByCropName(cropName);
        }

        // Get previous day prices for calculating change
        LocalDate previousDate = today.minusDays(1);
        Map<String, Double> previousPrices = mandiPriceRepository
                .findByCropNameAndPriceDate(cropName, previousDate)
                .stream()
                .collect(Collectors.toMap(
                        MandiPrice::getMandiName,
                        MandiPrice::getModalPrice,
                        (a, b) -> a
                ));

        return prices.stream()
                .map(price -> {
                    Double prevPrice = previousPrices.get(price.getMandiName());
                    double priceChange = 0.0;
                    if (prevPrice != null && prevPrice > 0) {
                        priceChange = ((price.getModalPrice() - prevPrice) / prevPrice) * 100;
                    }

                    return MandiComparisonDTO.builder()
                            .mandiName(price.getMandiName())
                            .state(price.getState())
                            .district(price.getDistrict())
                            .modalPrice(price.getModalPrice())
                            .minimumPrice(price.getMinimumPrice())
                            .maximumPrice(price.getMaximumPrice())
                            .demandLevel(calculateDemandLevel(price))
                            .priceChange(Math.round(priceChange * 100.0) / 100.0)
                            .build();
                })
                .sorted(Comparator.comparingDouble(MandiComparisonDTO::getModalPrice).reversed())
                .collect(Collectors.toList());
    }

    // ============================================
    // PRICE ALERTS
    // ============================================
    public ApiResponse createPriceAlert(PriceAlertRequest request, String token) {
        try {
            Long farmerId = jwtService.extractUserId(token.replace("Bearer ", ""));

            PriceAlert alert = PriceAlert.builder()
                    .farmerId(farmerId)
                    .cropName(request.getCropName())
                    .targetPrice(request.getTargetPrice())
                    .condition(request.getCondition())
                    .active(true)
                    .createdAt(LocalDateTime.now())
                    .build();

            priceAlertRepository.save(alert);

            return new ApiResponse(true, "Price alert created successfully!");
        } catch (Exception e) {
            return new ApiResponse(false, "Failed to create price alert: " + e.getMessage());
        }
    }

    public List<PriceAlertDTO> getFarmerAlerts(String token) {
        Long farmerId = jwtService.extractUserId(token.replace("Bearer ", ""));
        List<PriceAlert> alerts = priceAlertRepository.findByFarmerIdAndActiveTrue(farmerId);

        return alerts.stream()
                .map(this::convertToAlertDTO)
                .collect(Collectors.toList());
    }

    public ApiResponse deleteAlert(Long alertId, String token) {
        try {
            Long farmerId = jwtService.extractUserId(token.replace("Bearer ", ""));

            PriceAlert alert = priceAlertRepository.findById(alertId)
                    .orElseThrow(() -> new RuntimeException("Alert not found"));

            if (!alert.getFarmerId().equals(farmerId)) {
                return new ApiResponse(false, "Unauthorized to delete this alert");
            }

            priceAlertRepository.delete(alert);
            return new ApiResponse(true, "Alert deleted successfully!");
        } catch (Exception e) {
            return new ApiResponse(false, "Failed to delete alert: " + e.getMessage());
        }
    }

    // ============================================
    // ADDITIONAL USEFUL METHODS
    // ============================================

    /**
     * Get all available crop names
     */
    public List<String> getAllCropNames() {
        return mandiPriceRepository.findDistinctCropNames();
    }

    /**
     * Get all mandi names
     */
    public List<String> getAllMandiNames() {
        return mandiPriceRepository.findDistinctMandiNames();
    }

    /**
     * Get prices for specific mandi
     */
    public List<MandiPriceDTO> getPricesByMandi(String mandiName) {
        List<MandiPrice> prices = mandiPriceRepository.findByMandiName(mandiName);
        return prices.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ============================================
    // HELPER METHODS
    // ============================================

    /**
     * Calculate demand level based on price difference
     */
    private String calculateDemandLevel(MandiPrice price) {
        double priceRange = price.getMaximumPrice() - price.getMinimumPrice();
        double modalPosition = price.getModalPrice() - price.getMinimumPrice();

        if (priceRange == 0) return "MEDIUM";

        double ratio = modalPosition / priceRange;

        if (ratio > 0.7) return "HIGH";
        if (ratio > 0.4) return "MEDIUM";
        return "LOW";
    }

    /**
     * Calculate price change percentage
     */
    private Double calculatePriceChange(String mandiName, String cropName, Double currentPrice) {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        List<MandiPrice> yesterdayPrices = mandiPriceRepository
                .findByCropNameAndPriceDate(cropName, yesterday);

        Optional<MandiPrice> previousPrice = yesterdayPrices.stream()
                .filter(p -> p.getMandiName().equals(mandiName))
                .findFirst();

        if (previousPrice.isPresent() && previousPrice.get().getModalPrice() > 0) {
            double prev = previousPrice.get().getModalPrice();
            return Math.round(((currentPrice - prev) / prev) * 100 * 100.0) / 100.0;
        }

        return 0.0;
    }

    /**
     * Convert MandiPrice entity to DTO
     */
    private MandiPriceDTO convertToDTO(MandiPrice price) {
        return MandiPriceDTO.builder()
                .id(price.getId())
                .cropName(price.getCropName())
                .mandiName(price.getMandiName())
                .state(price.getState())
                .district(price.getDistrict())
                .minimumPrice(price.getMinimumPrice())
                .maximumPrice(price.getMaximumPrice())
                .modalPrice(price.getModalPrice())
                .priceDate(price.getPriceDate() != null ? price.getPriceDate().toString() : null)
                .priceChange(calculatePriceChange(price.getMandiName(), price.getCropName(), price.getModalPrice()))
                .demandLevel(calculateDemandLevel(price))
                .build();
    }

    /**
     * Convert MandiPrice to NearbyMandiDTO
     */
    private NearbyMandiDTO convertToNearbyDTO(MandiPrice price) {
        return NearbyMandiDTO.builder()
                .mandiName(price.getMandiName())
                .state(price.getState())
                .district(price.getDistrict())
                .modalPrice(price.getModalPrice())
                .minimumPrice(price.getMinimumPrice())
                .maximumPrice(price.getMaximumPrice())
                .demandLevel(calculateDemandLevel(price))
                .build();
    }

    /**
     * Convert PriceAlert entity to DTO
     */
    private PriceAlertDTO convertToAlertDTO(PriceAlert alert) {
        return PriceAlertDTO.builder()
                .id(alert.getId())
                .cropName(alert.getCropName())
                .targetPrice(alert.getTargetPrice())
                .condition(alert.getCondition())
                .createdAt(alert.getCreatedAt() != null ? alert.getCreatedAt().toString() : null)
                .isActive(alert.getActive())
                .build();
    }
}