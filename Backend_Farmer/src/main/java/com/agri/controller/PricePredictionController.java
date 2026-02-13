package com.agri.controller;

import com.agri.dto.*;
import com.agri.service.PricePredictionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/price-prediction")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
@Slf4j
public class PricePredictionController {

    @Autowired
    private PricePredictionService predictionService;

    /**
     * GET /api/price-prediction/predict/{cropName}
     * Generate price predictions for a crop
     */
    @GetMapping("/predict/{cropName}")
    public ResponseEntity<Map<String, Object>> predictPrices(
            @PathVariable String cropName,
            @RequestParam(required = false, defaultValue = "7") Integer days
    ) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            log.info("Predicting prices for crop: {}, days: {}", cropName, days);

            PricePredictionRequest request = PricePredictionRequest.builder()
                    .cropName(cropName)
                    .days(days)
                    .build();

            PricePredictionSummary summary = predictionService.predictPrices(request);
            
            // Check if predictions were generated
            if (summary.getPredictions() == null || summary.getPredictions().isEmpty()) {
                log.warn("No predictions generated for {}", cropName);
                response.put("success", false);
                response.put("message", "No predictions could be generated for " + cropName);
                response.put("data", null);
                return ResponseEntity.ok(response);
            }
            
            response.put("success", true);
            response.put("message", "Predictions generated successfully");
            response.put("data", summary);
            
            log.info("Returning {} predictions for {}", summary.getPredictions().size(), cropName);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error predicting prices for {}: {}", cropName, e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Failed to predict prices: " + e.getMessage());
            response.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * POST /api/price-prediction/predict
     * Generate predictions with detailed request
     */
    @PostMapping("/predict")
    public ResponseEntity<Map<String, Object>> predictPricesDetailed(@RequestBody PricePredictionRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            log.info("Detailed prediction request for crop: {}", request.getCropName());

            PricePredictionSummary summary = predictionService.predictPrices(request);
            
            response.put("success", true);
            response.put("message", "Predictions generated");
            response.put("data", summary);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error in detailed prediction: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * GET /api/price-prediction/latest/{cropName}
     * Get latest prediction for a crop
     */
    @GetMapping("/latest/{cropName}")
    public ResponseEntity<Map<String, Object>> getLatestPrediction(@PathVariable String cropName) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            log.info("Fetching latest prediction for: {}", cropName);

            PricePredictionSummary summary = predictionService.getLatestPrediction(cropName);
            
            response.put("success", true);
            response.put("message", "Latest prediction");
            response.put("data", summary);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error fetching latest prediction: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * GET /api/price-prediction/history/{cropName}
     * Get prediction history for a crop
     */
    @GetMapping("/history/{cropName}")
    public ResponseEntity<Map<String, Object>> getPredictionHistory(
            @PathVariable String cropName,
            @RequestParam(required = false, defaultValue = "7") Integer days
    ) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            log.info("Fetching prediction history for: {}", cropName);

            List<PricePredictionDTO> history = predictionService.getPredictionHistory(cropName, days);
            
            response.put("success", true);
            response.put("message", "Prediction history");
            response.put("data", history);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error fetching history: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * OPTIONS handler for CORS preflight
     */
    @RequestMapping(method = RequestMethod.OPTIONS, value = "/**")
    public ResponseEntity<?> handleOptions() {
        return ResponseEntity.ok().build();
    }
}