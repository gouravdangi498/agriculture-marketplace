package com.agri.dto;

import com.agri.entity.Buyer;
import lombok.*;
import java.time.LocalDateTime;

public class BuyerDTO {
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BuyerListResponse {
        private Long id;
        private Long userId;
        
        // User Details
        private String name;
        private String email;
        private String phone;
        
        // Buyer Details
        private String companyName;
        private String companyAddress;
        private String gstNumber;
        private String licenseNumber;
        private Buyer.BuyerType buyerType;
        private String city;
        private String state;
        private String pincode;
        private Double rating;
        private Integer totalPurchases;
        
        // Status
        private String status;
        private LocalDateTime createdAt;
        
        // Stats (optional)
        private Integer totalBookingsWithFarmer;
        private Double totalAmountSpent;
    }
}