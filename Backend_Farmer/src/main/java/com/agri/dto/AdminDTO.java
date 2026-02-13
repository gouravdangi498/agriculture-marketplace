package com.agri.dto;

import com.agri.entity.User;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

public class AdminDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DashboardStats {
        private Long totalFarmers;
        private Long totalBuyers;
        private Long totalCrops;
        private Long totalBookings;
        private Long pendingApprovals;
        private Long activeListings;
        private Double totalRevenue;
        private List<RecentActivity> recentActivities;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentActivity {
        private String type;
        private String message;
        private LocalDateTime timestamp;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserApprovalRequest {
        private Long userId;
        private User.Status status;
        private String message;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MandiPriceUpdateRequest {
        private String cropName;
        private String mandiName;
        private String state;
        private String district;
        private Double minimumPrice;
        private Double maximumPrice;
        private Double modalPrice;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BroadcastMessageRequest {
        private String title;
        private String message;
        private List<User.Role> targetRoles; // FARMER, BUYER, or both
    }
}