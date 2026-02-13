package com.agri.service;

import com.agri.dto.AdminDTO.*;
import com.agri.entity.*;
import com.agri.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {
    
    private final UserRepository userRepository;
    private final FarmerRepository farmerRepository;
    private final BuyerRepository buyerRepository;
    private final CropRepository cropRepository;
    private final BookingRepository bookingRepository;
    private final MandiPriceRepository mandiPriceRepository;
    private final NotificationService notificationService;
    
    // ==================== DASHBOARD ====================
    
    public DashboardStats getDashboardStats() {
        Long totalFarmers = userRepository.countByRole(User.Role.FARMER);
        Long totalBuyers = userRepository.countByRole(User.Role.BUYER);
        Long totalCrops = cropRepository.count();
        Long totalBookings = bookingRepository.count();
        Long pendingApprovals = userRepository.countByRoleAndStatus(User.Role.BUYER, User.Status.PENDING);
        Long activeListings = cropRepository.countAvailableCrops();
        Double totalRevenue = bookingRepository.getTotalRevenue();
        
        List<RecentActivity> activities = getRecentActivities();
        
        return DashboardStats.builder()
                .totalFarmers(totalFarmers)
                .totalBuyers(totalBuyers)
                .totalCrops(totalCrops)
                .totalBookings(totalBookings)
                .pendingApprovals(pendingApprovals)
                .activeListings(activeListings)
                .totalRevenue(totalRevenue != null ? totalRevenue : 0.0)
                .recentActivities(activities)
                .build();
    }
    
    private List<RecentActivity> getRecentActivities() {
        List<RecentActivity> activities = new ArrayList<>();
        
        // Get recent bookings
        List<Booking> recentBookings = bookingRepository.findBookingsBetweenDates(
                LocalDateTime.now().minusDays(7), LocalDateTime.now());
        
        for (Booking booking : recentBookings.stream().limit(10).collect(Collectors.toList())) {
            activities.add(RecentActivity.builder()
                    .type("BOOKING")
                    .message("New booking #" + booking.getBookingNumber() + " by " + booking.getBuyer().getUser().getName())
                    .timestamp(booking.getCreatedAt())
                    .build());
        }
        
        return activities;
    }
    
    // ==================== USER MANAGEMENT ====================
    
    public List<User> getAllFarmers() {
        return userRepository.findByRole(User.Role.FARMER);
    }
    
    public List<User> getAllBuyers() {
        return userRepository.findByRole(User.Role.BUYER);
    }
    
    public List<User> getPendingBuyers() {
        return userRepository.findByRoleAndStatus(User.Role.BUYER, User.Status.PENDING);
    }
    
    // ⭐ BUYER APPROVAL SYSTEM
    @Transactional
    public User approveBuyer(UserApprovalRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found!"));
        
        if (user.getRole() != User.Role.BUYER) {
            throw new RuntimeException("User is not a buyer!");
        }
        
        user.setStatus(request.getStatus());
        user = userRepository.save(user);
        
        // Send notification to buyer
        String title;
        String message;
        
        switch (request.getStatus()) {
            case APPROVED:
                title = "Account Approved! 🎉";
                message = "Congratulations! Your buyer account has been approved. You can now access the marketplace.";
                break;
            case REJECTED:
                title = "Account Rejected";
                message = "Your buyer account has been rejected. " + 
                         (request.getMessage() != null ? "Reason: " + request.getMessage() : "Please contact admin for details.");
                break;
            case BLOCKED:
                title = "Account Blocked";
                message = "Your account has been blocked. " +
                         (request.getMessage() != null ? "Reason: " + request.getMessage() : "Please contact admin.");
                break;
            default:
                title = "Account Status Updated";
                message = "Your account status has been updated to: " + request.getStatus();
        }
        
        notificationService.sendNotification(user, title, message, Notification.NotificationType.SYSTEM);
        
        return user;
    }
    
    @Transactional
    public User blockUser(Long userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        
        user.setStatus(User.Status.BLOCKED);
        user = userRepository.save(user);
        
        notificationService.sendNotification(user, "Account Blocked", 
                "Your account has been blocked. Reason: " + reason, Notification.NotificationType.SYSTEM);
        
        return user;
    }
    
    @Transactional
    public User unblockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        
        user.setStatus(User.Status.APPROVED);
        user = userRepository.save(user);
        
        notificationService.sendNotification(user, "Account Unblocked", 
                "Your account has been unblocked. You can now access the platform.", Notification.NotificationType.SYSTEM);
        
        return user;
    }
    
    // ==================== MANDI PRICE MANAGEMENT ====================
    
    @Transactional
    public MandiPrice updateMandiPrice(MandiPriceUpdateRequest request) {
        MandiPrice price = mandiPriceRepository
                .findByCropNameAndMandiName(request.getCropName(), request.getMandiName())
                .orElse(new MandiPrice());
        
        price.setCropName(request.getCropName());
        price.setMandiName(request.getMandiName());
        price.setState(request.getState());
        price.setDistrict(request.getDistrict());
        price.setMinimumPrice(request.getMinimumPrice());
        price.setMaximumPrice(request.getMaximumPrice());
        price.setModalPrice(request.getModalPrice());
        price.setPriceDate(LocalDate.now());
        
        return mandiPriceRepository.save(price);
    }
    
    public List<MandiPrice> getAllMandiPrices() {
        return mandiPriceRepository.findAll();
    }
    
    public List<MandiPrice> getMandiPricesByCrop(String cropName) {
        return mandiPriceRepository.findByCropName(cropName);
    }
    
    // ==================== BOOKING MANAGEMENT ====================
    
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
    
    public List<Booking> getBookingsByStatus(Booking.BookingStatus status) {
        return bookingRepository.findByStatus(status);
    }
    
    // ==================== BROADCAST MESSAGE ====================
    
    @Transactional
    public void broadcastMessage(BroadcastMessageRequest request) {
        List<User> targetUsers = new ArrayList<>();
        
        for (User.Role role : request.getTargetRoles()) {
            targetUsers.addAll(userRepository.findByRoleAndStatus(role, User.Status.APPROVED));
        }
        
        for (User user : targetUsers) {
            notificationService.sendNotification(user, request.getTitle(), 
                    request.getMessage(), Notification.NotificationType.SYSTEM);
        }
    }
    
    // ==================== CROP MANAGEMENT ====================
    
    public List<Crop> getAllCrops() {
        return cropRepository.findAll();
    }
    
    @Transactional
    public void deleteCrop(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new RuntimeException("Crop not found!"));
        
        // Notify farmer
        notificationService.sendNotification(crop.getFarmer().getUser(), 
                "Crop Removed", 
                "Your crop listing '" + crop.getCropName() + "' has been removed by admin.",
                Notification.NotificationType.SYSTEM);
        
        cropRepository.delete(crop);
    }
}