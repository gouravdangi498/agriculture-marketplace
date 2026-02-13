package com.agri.controller;

import com.agri.dto.BookingDTO.*;
import com.agri.dto.CropDTO.*;
import com.agri.service.FarmerService;
import com.agri.dto.BuyerDTO.BuyerListResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/farmer")
@RequiredArgsConstructor
@PreAuthorize("hasRole('FARMER')")
public class FarmerController {
    
    private final FarmerService farmerService;
    
    // ==================== DASHBOARD ====================
    
    @GetMapping("/dashboard/{userId}")
    public ResponseEntity<FarmerService.FarmerDashboardStats> getDashboard(@PathVariable Long userId) {
        return ResponseEntity.ok(farmerService.getDashboardStats(userId));
    }
    
    // ==================== CROP MANAGEMENT ====================
    
    @PostMapping("/crops/{userId}")
    public ResponseEntity<CropResponse> addCrop(
            @PathVariable Long userId,
            @Valid @RequestBody CreateCropRequest request) {
        return ResponseEntity.ok(farmerService.addCrop(userId, request));
    }
    
    @PutMapping("/crops/{userId}/{cropId}")
    public ResponseEntity<CropResponse> updateCrop(
            @PathVariable Long userId,
            @PathVariable Long cropId,
            @RequestBody UpdateCropRequest request) {
        return ResponseEntity.ok(farmerService.updateCrop(userId, cropId, request));
    }
    
    @DeleteMapping("/crops/{userId}/{cropId}")
    public ResponseEntity<String> deleteCrop(
            @PathVariable Long userId,
            @PathVariable Long cropId) {
        farmerService.deleteCrop(userId, cropId);
        return ResponseEntity.ok("Crop deleted successfully!");
    }
    
    @GetMapping("/crops/{userId}")
    public ResponseEntity<List<CropResponse>> getMyCrops(@PathVariable Long userId) {
        return ResponseEntity.ok(farmerService.getMyCrops(userId));
    }
    
    @GetMapping("/crops/detail/{cropId}")
    public ResponseEntity<CropResponse> getCropById(@PathVariable Long cropId) {
        return ResponseEntity.ok(farmerService.getCropById(cropId));
    }
    
 // ==================== BUYER LIST ENDPOINTS ====================

    /**
     * Get all buyers who have booked from this farmer
     */
    @GetMapping("/buyers/my-buyers/{userId}")
    public ResponseEntity<List<BuyerListResponse>> getMyBuyers(@PathVariable Long userId) {
        return ResponseEntity.ok(farmerService.getBuyersWhoBookedFromMe(userId));
    }

    /**
     * Get all active buyers in system
     */
    @GetMapping("/buyers/all/{userId}")
    public ResponseEntity<List<BuyerListResponse>> getAllBuyers(@PathVariable Long userId) {
        return ResponseEntity.ok(farmerService.getAllActiveBuyers(userId));
    }

    /**
     * Get specific buyer details
     */
    @GetMapping("/buyers/{userId}/{buyerId}")
    public ResponseEntity<BuyerListResponse> getBuyerDetails(
            @PathVariable Long userId,
            @PathVariable Long buyerId) {
        return ResponseEntity.ok(farmerService.getBuyerDetails(userId, buyerId));
    }

    // ==================== BOOKING MANAGEMENT ====================
    
    @GetMapping("/bookings/{userId}")
    public ResponseEntity<List<BookingResponse>> getMyBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(farmerService.getMyBookings(userId));
    }
    
    @GetMapping("/bookings/pending/{userId}")
    public ResponseEntity<List<BookingResponse>> getPendingBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(farmerService.getPendingBookings(userId));
    }
    
    @PutMapping("/bookings/{userId}/{bookingId}")
    public ResponseEntity<BookingResponse> updateBookingStatus(
            @PathVariable Long userId,
            @PathVariable Long bookingId,
            @RequestBody UpdateBookingStatusRequest request) {
        return ResponseEntity.ok(farmerService.updateBookingStatus(userId, bookingId, request));
    }
}