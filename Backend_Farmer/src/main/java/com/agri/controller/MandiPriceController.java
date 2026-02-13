package com.agri.controller;

import com.agri.dto.*;
import com.agri.service.MandiPriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mandi")
@CrossOrigin(origins = "*")
public class MandiPriceController {

    @Autowired
    private MandiPriceService mandiPriceService;

    /**
     * Get today's prices for all crops
     */
    @GetMapping("/prices/today")
    public ResponseEntity<List<MandiPriceDTO>> getTodayPrices() {
        return ResponseEntity.ok(mandiPriceService.getTodayPrices());
    }

    /**
     * Get price history for specific crop
     */
    @GetMapping("/prices/history/{cropName}")
    public ResponseEntity<List<PriceHistoryDTO>> getPriceHistory(
            @PathVariable String cropName,
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(mandiPriceService.getPriceHistory(cropName, days));
    }

    /**
     * Get all mandis (nearby - since we don't have coordinates)
     */
    @GetMapping("/nearby")
    public ResponseEntity<List<NearbyMandiDTO>> getNearbyMandis(
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(defaultValue = "50") int radiusKm) {
        return ResponseEntity.ok(mandiPriceService.getNearbyMandis(latitude, longitude, radiusKm));
    }

    /**
     * Get mandis by state
     */
    @GetMapping("/by-state/{state}")
    public ResponseEntity<List<NearbyMandiDTO>> getMandisByState(
            @PathVariable String state) {
        return ResponseEntity.ok(mandiPriceService.getMandisByState(state));
    }

    /**
     * Get price comparison across mandis for a crop
     */
    @GetMapping("/prices/compare/{cropName}")
    public ResponseEntity<List<MandiComparisonDTO>> comparePrices(
            @PathVariable String cropName) {
        return ResponseEntity.ok(mandiPriceService.comparePricesAcrossMandis(cropName));
    }

    /**
     * Get all available crop names
     */
    @GetMapping("/crops")
    public ResponseEntity<List<String>> getAllCrops() {
        return ResponseEntity.ok(mandiPriceService.getAllCropNames());
    }

    /**
     * Get all mandi names
     */
    @GetMapping("/names")
    public ResponseEntity<List<String>> getAllMandiNames() {
        return ResponseEntity.ok(mandiPriceService.getAllMandiNames());
    }

    /**
     * Get prices for specific mandi
     */
    @GetMapping("/prices/mandi/{mandiName}")
    public ResponseEntity<List<MandiPriceDTO>> getPricesByMandi(
            @PathVariable String mandiName) {
        return ResponseEntity.ok(mandiPriceService.getPricesByMandi(mandiName));
    }

    /**
     * Set price alert
     */
    @PostMapping("/alerts")
    public ResponseEntity<ApiResponse> setPriceAlert(
            @RequestBody PriceAlertRequest request,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(mandiPriceService.createPriceAlert(request, token));
    }

    /**
     * Get farmer's price alerts
     */
    @GetMapping("/alerts")
    public ResponseEntity<List<PriceAlertDTO>> getMyAlerts(
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(mandiPriceService.getFarmerAlerts(token));
    }

    /**
     * Delete price alert
     */
    @DeleteMapping("/alerts/{alertId}")
    public ResponseEntity<ApiResponse> deleteAlert(
            @PathVariable Long alertId,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(mandiPriceService.deleteAlert(alertId, token));
    }
}