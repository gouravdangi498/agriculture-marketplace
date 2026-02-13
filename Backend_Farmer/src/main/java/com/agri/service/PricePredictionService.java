package com.agri.service;

import com.agri.dto.*;
import com.agri.entity.*;
import com.agri.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PricePredictionService {

    @Autowired
    private PricePredictionRepository predictionRepository;

    @Autowired
    private MandiPriceRepository mandiPriceRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${ai.service.url:http://localhost:5000}")
    private String aiServiceUrl;

    private static final int MIN_REQUIRED_DATA_POINTS = 3;

    // ============================================
    // PREDICT FUTURE PRICES
    // ============================================
    public PricePredictionSummary predictPrices(PricePredictionRequest request) {
        try {
            String cropName = request.getCropName();
            int days = request.getDays() != null ? request.getDays() : 7;

            log.info("Getting predictions for crop: {}, days: {}", cropName, days);

            // Step 1: Get historical price data (last 30 days)
            List<PriceHistoryDTO> historicalData = getHistoricalPriceData(cropName, 30);

            // ✅ FIX 1: Check for minimum data points BEFORE proceeding
            if (historicalData.isEmpty()) {
                log.warn("No historical data available for {}", cropName);
                throw new RuntimeException("No historical data available for " + cropName + ". Please add price records first.");
            }

            if (historicalData.size() < MIN_REQUIRED_DATA_POINTS) {
                log.warn("Insufficient data for {}: {} points (minimum {} required)", 
                    cropName, historicalData.size(), MIN_REQUIRED_DATA_POINTS);
                throw new RuntimeException(
                    String.format("Insufficient historical data. Need at least %d price records, got %d. Please add more price history data.",
                        MIN_REQUIRED_DATA_POINTS, historicalData.size())
                );
            }

            log.info("Found {} historical price records for {}", historicalData.size(), cropName);

            // Step 2: Call AI Service for prediction
            AIPredictionResponse aiResponse = callAIService(cropName, historicalData, days);

            if (!aiResponse.isSuccess()) {
                log.error("AI prediction failed: {}", aiResponse.getMessage());
                throw new RuntimeException("AI prediction failed: " + aiResponse.getMessage());
            }

            // ✅ FIX 2: Validate AI response has predictions
            if (aiResponse.getPredictions() == null || aiResponse.getPredictions().isEmpty()) {
                log.error("AI service returned no predictions for {}", cropName);
                throw new RuntimeException("AI service returned no predictions");
            }

            log.info("AI service returned {} predictions", aiResponse.getPredictions().size());

            // Step 3: Save predictions to database
            List<PricePredictionDTO> predictions = savePredictions(cropName, aiResponse);

            // ✅ FIX 3: Check if predictions were actually saved before logging success
            if (predictions.isEmpty()) {
                log.warn("No predictions were saved to database for {}", cropName);
                throw new RuntimeException("Failed to save predictions to database");
            }

            log.info("Saved {} predictions to database", predictions.size());

            // Step 4: Calculate summary and recommendation
            PricePredictionSummary summary = generateSummary(cropName, predictions, aiResponse);

            log.info("Successfully generated prediction summary for {} with {} predictions", 
                cropName, predictions.size());
            
            return summary;

        } catch (Exception e) {
            log.error("Error predicting prices for {}: {}", request.getCropName(), e.getMessage(), e);
            
            // ✅ FIX 4: Rethrow the exception instead of returning fallback to show proper error to user
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    // ============================================
    // GET PREDICTION HISTORY
    // ============================================
    public List<PricePredictionDTO> getPredictionHistory(String cropName, int days) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);

        List<PricePrediction> predictions = predictionRepository
                .findByCropNameAndPredictionDateBetween(cropName, startDate, endDate);

        return predictions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ============================================
    // GET LATEST PREDICTION
    // ============================================
    public PricePredictionSummary getLatestPrediction(String cropName) {
        Optional<PricePrediction> latest = predictionRepository
                .findFirstByCropNameOrderByPredictionDateDesc(cropName);

        if (latest.isEmpty()) {
            // Generate new prediction if none exists
            return predictPrices(PricePredictionRequest.builder()
                    .cropName(cropName)
                    .days(7)
                    .build());
        }

        // Get all upcoming predictions
        List<PricePrediction> upcomingPredictions = predictionRepository
                .getUpcomingPredictions(cropName, LocalDate.now());

        List<PricePredictionDTO> predictionDTOs = upcomingPredictions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // Generate summary
        return generateSummaryFromExisting(cropName, predictionDTOs);
    }

    // ============================================
    // HELPER METHODS
    // ============================================

    /**
     * Get historical price data for AI model
     */
    private List<PriceHistoryDTO> getHistoricalPriceData(String cropName, int days) {
        LocalDate startDate = LocalDate.now().minusDays(days);
        List<MandiPrice> prices = mandiPriceRepository
                .findByCropNameAndPriceDateAfterOrderByPriceDateAsc(cropName, startDate);

        if (prices.isEmpty()) {
            log.warn("No price records found for {} in last {} days", cropName, days);
            return new ArrayList<>();
        }

        // Group by date and calculate average
        Map<LocalDate, DoubleSummaryStatistics> statsByDate = prices.stream()
                .collect(Collectors.groupingBy(
                        MandiPrice::getPriceDate,
                        Collectors.summarizingDouble(MandiPrice::getModalPrice)
                ));

        Map<LocalDate, Double> minPriceByDate = prices.stream()
                .collect(Collectors.groupingBy(
                        MandiPrice::getPriceDate,
                        Collectors.averagingDouble(MandiPrice::getMinimumPrice)
                ));

        Map<LocalDate, Double> maxPriceByDate = prices.stream()
                .collect(Collectors.groupingBy(
                        MandiPrice::getPriceDate,
                        Collectors.averagingDouble(MandiPrice::getMaximumPrice)
                ));

        return statsByDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> PriceHistoryDTO.builder()
                        .date(entry.getKey().toString())
                        .price(Math.round(entry.getValue().getAverage() * 100.0) / 100.0)
                        .minPrice(Math.round(minPriceByDate.getOrDefault(entry.getKey(), 0.0) * 100.0) / 100.0)
                        .maxPrice(Math.round(maxPriceByDate.getOrDefault(entry.getKey(), 0.0) * 100.0) / 100.0)
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Call Python AI Service for prediction
     */
    private AIPredictionResponse callAIService(String cropName, 
                                               List<PriceHistoryDTO> historicalData, 
                                               int days) {
        try {
            // Prepare request
            List<HistoricalPriceData> priceData = historicalData.stream()
                    .map(h -> HistoricalPriceData.builder()
                            .date(h.getDate())
                            .price(h.getPrice())
                            .minPrice(h.getMinPrice())
                            .maxPrice(h.getMaxPrice())
                            .build())
                    .collect(Collectors.toList());

            AIPredictionRequest request = AIPredictionRequest.builder()
                    .cropName(cropName)
                    .historicalPrices(priceData)
                    .forecastDays(days)
                    .build();

            // Call AI service
            String url = aiServiceUrl + "/predict";
            log.info("Calling AI service at: {} with {} data points", url, priceData.size());
            
            AIPredictionResponse response = restTemplate.postForObject(
                    url, 
                    request, 
                    AIPredictionResponse.class
            );

            if (response == null) {
                log.warn("AI service returned null response");
                throw new RuntimeException("AI service returned no response");
            }

            log.info("AI service response - success: {}, predictions: {}", 
                response.isSuccess(), 
                response.getPredictions() != null ? response.getPredictions().size() : 0);

            return response;

        } catch (Exception e) {
            log.error("Error calling AI service: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to connect to AI prediction service: " + e.getMessage(), e);
        }
    }

    /**
     * Save AI predictions to database
     */
    private List<PricePredictionDTO> savePredictions(String cropName, AIPredictionResponse aiResponse) {
        List<PricePredictionDTO> dtos = new ArrayList<>();

        if (aiResponse.getPredictions() == null || aiResponse.getPredictions().isEmpty()) {
            log.warn("No predictions to save for {}", cropName);
            return dtos;
        }

        // Get current price
        Double currentPrice = getCurrentPrice(cropName);
        
        if (currentPrice == 0.0) {
            log.warn("Current price is 0 for {}, using first historical price", cropName);
        }

        for (FuturePricePoint point : aiResponse.getPredictions()) {
            try {
                LocalDate predDate = LocalDate.parse(point.getDate());

                // ✅ FIX 5: Don't skip existing predictions, update them instead
                Optional<PricePrediction> existing = predictionRepository
                        .findByCropNameAndPredictionDate(cropName, predDate);
                
                double priceChange = currentPrice > 0 
                        ? ((point.getPredictedPrice() - currentPrice) / currentPrice) * 100 
                        : 0.0;

                String recommendation = getRecommendation(priceChange, aiResponse.getTrend());

                PricePrediction prediction;
                
                if (existing.isPresent()) {
                    // Update existing prediction
                    prediction = existing.get();
                    prediction.setPredictedPrice(point.getPredictedPrice());
                    prediction.setCurrentPrice(currentPrice);
                    prediction.setPriceChange(Math.round(priceChange * 100.0) / 100.0);
                    prediction.setConfidence(aiResponse.getConfidence());
                    prediction.setRecommendation(recommendation);
                    log.debug("Updating existing prediction for {} on {}", cropName, predDate);
                } else {
                    // Create new prediction
                    prediction = PricePrediction.builder()
                            .cropName(cropName)
                            .predictionDate(predDate)
                            .predictedPrice(point.getPredictedPrice())
                            .currentPrice(currentPrice)
                            .priceChange(Math.round(priceChange * 100.0) / 100.0)
                            .confidence(aiResponse.getConfidence())
                            .recommendation(recommendation)
                            .modelVersion("v1.0")
                            .predictionSource("LINEAR_REGRESSION")
                            .build();
                    log.debug("Creating new prediction for {} on {}", cropName, predDate);
                }

                PricePrediction saved = predictionRepository.save(prediction);
                dtos.add(convertToDTO(saved));
                
            } catch (Exception e) {
                log.error("Error saving prediction for {} on {}: {}", 
                    cropName, point.getDate(), e.getMessage());
            }
        }

        log.info("Successfully saved {} predictions for {}", dtos.size(), cropName);
        return dtos;
    }

    /**
     * Get current market price
     */
    private Double getCurrentPrice(String cropName) {
        List<MandiPrice> todayPrices = mandiPriceRepository
                .findByCropNameAndPriceDate(cropName, LocalDate.now());

        if (todayPrices.isEmpty()) {
            todayPrices = mandiPriceRepository.findLatestPricesByCrop(cropName);
        }

        if (todayPrices.isEmpty()) {
            log.warn("No current price found for {}", cropName);
            return 0.0;
        }

        return todayPrices.stream()
                .mapToDouble(MandiPrice::getModalPrice)
                .average()
                .orElse(0.0);
    }

    /**
     * Generate recommendation based on price change
     */
    private String getRecommendation(double priceChange, String trend) {
        if (priceChange > 5 || "UPWARD".equals(trend)) {
            return "HOLD";
        } else if (priceChange < -5 || "DOWNWARD".equals(trend)) {
            return "SELL";
        } else {
            return "MONITOR";
        }
    }

    /**
     * Generate prediction summary
     */
    private PricePredictionSummary generateSummary(String cropName, 
                                                   List<PricePredictionDTO> predictions, 
                                                   AIPredictionResponse aiResponse) {
        
        log.info("Generating summary for {} with {} predictions", cropName, predictions.size());
        
        // ✅ FIX 6: Better handling of empty predictions
        if (predictions == null || predictions.isEmpty()) {
            log.warn("No predictions available for summary generation for {}", cropName);
            
            Double currentPrice = getCurrentPrice(cropName);
            
            return PricePredictionSummary.builder()
                    .cropName(cropName)
                    .currentPrice(currentPrice)
                    .predictions(new ArrayList<>())
                    .overallTrend(aiResponse.getTrend() != null ? aiResponse.getTrend() : "STABLE")
                    .recommendation("MONITOR - Insufficient data for detailed predictions")
                    .reason("Not enough data points to generate reliable predictions")
                    .averagePredictedPrice(currentPrice)
                    .highestPrice(currentPrice)
                    .lowestPrice(currentPrice)
                    .bestSellingDate(LocalDate.now().toString())
                    .potentialProfit(0.0)
                    .build();
        }

        Double currentPrice = getCurrentPrice(cropName);
        
        DoubleSummaryStatistics stats = predictions.stream()
                .mapToDouble(PricePredictionDTO::getPredictedPrice)
                .summaryStatistics();

        // Find best selling date (highest price)
        PricePredictionDTO bestDay = predictions.stream()
                .max(Comparator.comparing(PricePredictionDTO::getPredictedPrice))
                .orElse(predictions.get(0));

        double potentialProfit = currentPrice > 0 
                ? ((bestDay.getPredictedPrice() - currentPrice) / currentPrice) * 100 
                : 0.0;

        String recommendation = potentialProfit > 5 
                ? "HOLD - Prices expected to rise. Wait for " + bestDay.getPredictionDate() 
                : potentialProfit < -5 
                    ? "SELL - Prices expected to fall. Sell within 2-3 days" 
                    : "MONITOR - Prices stable. Sell based on your convenience";

        String reason = generateReason(aiResponse.getTrend(), potentialProfit);

        return PricePredictionSummary.builder()
                .cropName(cropName)
                .currentPrice(currentPrice)
                .predictions(predictions)
                .overallTrend(aiResponse.getTrend())
                .recommendation(recommendation)
                .reason(reason)
                .averagePredictedPrice(Math.round(stats.getAverage() * 100.0) / 100.0)
                .highestPrice(Math.round(stats.getMax() * 100.0) / 100.0)
                .lowestPrice(Math.round(stats.getMin() * 100.0) / 100.0)
                .bestSellingDate(bestDay.getPredictionDate())
                .potentialProfit(Math.round(potentialProfit * 100.0) / 100.0)
                .build();
    }

    /**
     * Generate summary from existing predictions
     */
    private PricePredictionSummary generateSummaryFromExisting(String cropName, 
                                                               List<PricePredictionDTO> predictions) {
        if (predictions.isEmpty()) {
            return predictPrices(PricePredictionRequest.builder()
                    .cropName(cropName)
                    .days(7)
                    .build());
        }

        Double currentPrice = getCurrentPrice(cropName);
        
        DoubleSummaryStatistics stats = predictions.stream()
                .mapToDouble(PricePredictionDTO::getPredictedPrice)
                .summaryStatistics();

        PricePredictionDTO bestDay = predictions.stream()
                .max(Comparator.comparing(PricePredictionDTO::getPredictedPrice))
                .orElse(predictions.get(0));

        double avgChange = predictions.stream()
                .mapToDouble(PricePredictionDTO::getPriceChange)
                .average()
                .orElse(0.0);

        String trend = avgChange > 2 ? "UPWARD" : avgChange < -2 ? "DOWNWARD" : "STABLE";

        double potentialProfit = currentPrice > 0 
                ? ((bestDay.getPredictedPrice() - currentPrice) / currentPrice) * 100 
                : 0.0;

        return PricePredictionSummary.builder()
                .cropName(cropName)
                .currentPrice(currentPrice)
                .predictions(predictions)
                .overallTrend(trend)
                .recommendation(bestDay.getRecommendation())
                .reason(generateReason(trend, potentialProfit))
                .averagePredictedPrice(Math.round(stats.getAverage() * 100.0) / 100.0)
                .highestPrice(Math.round(stats.getMax() * 100.0) / 100.0)
                .lowestPrice(Math.round(stats.getMin() * 100.0) / 100.0)
                .bestSellingDate(bestDay.getPredictionDate())
                .potentialProfit(Math.round(potentialProfit * 100.0) / 100.0)
                .build();
    }

    /**
     * Generate reason for recommendation
     */
    private String generateReason(String trend, double potentialProfit) {
        if ("UPWARD".equals(trend)) {
            return String.format("Market trend is upward with potential %.1f%% profit", potentialProfit);
        } else if ("DOWNWARD".equals(trend)) {
            return String.format("Market trend is downward, potential %.1f%% loss if you wait", Math.abs(potentialProfit));
        } else {
            return "Market is stable. No significant price movement expected";
        }
    }

    /**
     * Convert entity to DTO
     */
    private PricePredictionDTO convertToDTO(PricePrediction prediction) {
        return PricePredictionDTO.builder()
                .id(prediction.getId())
                .cropName(prediction.getCropName())
                .predictionDate(prediction.getPredictionDate().toString())
                .predictedPrice(prediction.getPredictedPrice())
                .currentPrice(prediction.getCurrentPrice())
                .priceChange(prediction.getPriceChange())
                .confidence(prediction.getConfidence())
                .recommendation(prediction.getRecommendation())
                .modelVersion(prediction.getModelVersion())
                .build();
    }
}