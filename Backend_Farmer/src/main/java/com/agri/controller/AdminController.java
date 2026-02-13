package com.agri.controller;

import com.agri.dto.AdminDTO.*;
import com.agri.entity.*;
import com.agri.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    private final AdminService adminService;
    
    // ==================== DASHBOARD ====================
    
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }
    
    // ==================== USER MANAGEMENT ====================
    
    @GetMapping("/farmers")
    public ResponseEntity<List<User>> getAllFarmers() {
        return ResponseEntity.ok(adminService.getAllFarmers());
    }
    
    @GetMapping("/buyers")
    public ResponseEntity<List<User>> getAllBuyers() {
        return ResponseEntity.ok(adminService.getAllBuyers());
    }
    
    @GetMapping("/buyers/pending")
    public ResponseEntity<List<User>> getPendingBuyers() {
        return ResponseEntity.ok(adminService.getPendingBuyers());
    }
    
    // ⭐ BUYER APPROVAL ENDPOINTS
    @PostMapping("/buyers/approve")
    public ResponseEntity<User> approveBuyer(@RequestBody UserApprovalRequest request) {
        return ResponseEntity.ok(adminService.approveBuyer(request));
    }
    
    @PostMapping("/users/{userId}/block")
    public ResponseEntity<User> blockUser(
            @PathVariable Long userId,
            @RequestParam String reason) {
        return ResponseEntity.ok(adminService.blockUser(userId, reason));
    }
    
    @PostMapping("/users/{userId}/unblock")
    public ResponseEntity<User> unblockUser(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.unblockUser(userId));
    }
    
    // ==================== MANDI PRICE MANAGEMENT ====================
    
    @PostMapping("/mandi-prices")
    public ResponseEntity<MandiPrice> updateMandiPrice(@RequestBody MandiPriceUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateMandiPrice(request));
    }
    
    @GetMapping("/mandi-prices")
    public ResponseEntity<List<MandiPrice>> getAllMandiPrices() {
        return ResponseEntity.ok(adminService.getAllMandiPrices());
    }
    
    @GetMapping("/mandi-prices/{cropName}")
    public ResponseEntity<List<MandiPrice>> getMandiPricesByCrop(@PathVariable String cropName) {
        return ResponseEntity.ok(adminService.getMandiPricesByCrop(cropName));
    }
    
    // ==================== BOOKING MANAGEMENT ====================
    
    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(adminService.getAllBookings());
    }
    
    @GetMapping("/bookings/status/{status}")
    public ResponseEntity<List<Booking>> getBookingsByStatus(@PathVariable Booking.BookingStatus status) {
        return ResponseEntity.ok(adminService.getBookingsByStatus(status));
    }
    
    // ==================== CROP MANAGEMENT ====================
    
    @GetMapping("/crops")
    public ResponseEntity<List<Crop>> getAllCrops() {
        return ResponseEntity.ok(adminService.getAllCrops());
    }
    
    @DeleteMapping("/crops/{cropId}")
    public ResponseEntity<String> deleteCrop(@PathVariable Long cropId) {
        adminService.deleteCrop(cropId);
        return ResponseEntity.ok("Crop deleted successfully!");
    }
    
    // ==================== BROADCAST MESSAGE ====================
    
    @PostMapping("/broadcast")
    public ResponseEntity<String> broadcastMessage(@RequestBody BroadcastMessageRequest request) {
        adminService.broadcastMessage(request);
        return ResponseEntity.ok("Message broadcasted successfully!");
    }
}