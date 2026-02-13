package com.agri.controller;

import com.agri.dto.BookingDTO.*;
import com.agri.dto.CropDTO.*;
import com.agri.service.BuyerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/buyer")
@RequiredArgsConstructor
@PreAuthorize("hasRole('BUYER')")
public class BuyerController {
    
    private final BuyerService buyerService;
    
    // ==================== DASHBOARD ====================
    
    @GetMapping("/dashboard/{userId}")
    public ResponseEntity<BuyerService.BuyerDashboardStats> getDashboard(@PathVariable Long userId) {
        return ResponseEntity.ok(buyerService.getDashboardStats(userId));
    }
    
    // ==================== CROP BROWSING ====================
    
    @PostMapping("/crops/search")
    public ResponseEntity<Page<CropResponse>> searchCrops(@RequestBody CropSearchRequest request) {
        return ResponseEntity.ok(buyerService.searchCrops(request));
    }
    
    @GetMapping("/crops/available")
    public ResponseEntity<List<CropResponse>> getAvailableCrops() {
        return ResponseEntity.ok(buyerService.getAvailableCrops());
    }
    
    @GetMapping("/crops/{cropId}")
    public ResponseEntity<CropResponse> getCropDetails(@PathVariable Long cropId) {
        return ResponseEntity.ok(buyerService.getCropDetails(cropId));
    }
    
    // ==================== BOOKING MANAGEMENT ====================
    
    @PostMapping("/bookings/{userId}")
    public ResponseEntity<BookingResponse> createBooking(
            @PathVariable Long userId,
            @Valid @RequestBody CreateBookingRequest request) {
        return ResponseEntity.ok(buyerService.createBooking(userId, request));
    }
    
    @GetMapping("/bookings/{userId}")
    public ResponseEntity<List<BookingResponse>> getMyBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(buyerService.getMyBookings(userId));
    }
    
    @GetMapping("/bookings/{userId}/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingDetails(
            @PathVariable Long userId,
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(buyerService.getBookingDetails(userId, bookingId));
    }
    
    @DeleteMapping("/bookings/{userId}/{bookingId}")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long userId,
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(buyerService.cancelBooking(userId, bookingId));
    }
}