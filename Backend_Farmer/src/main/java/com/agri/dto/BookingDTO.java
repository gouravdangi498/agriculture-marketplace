package com.agri.dto;

import com.agri.entity.Booking;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

public class BookingDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateBookingRequest {
        @NotNull(message = "Crop ID is required")
        private Long cropId;

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        private Double quantity;

        private Double offeredPrice; // For negotiation

        private String message;

        private String deliveryAddress;

        private LocalDateTime expectedDeliveryDate;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateBookingStatusRequest {
        @NotNull(message = "Status is required")
        private Booking.BookingStatus status;

        private String response;

        private String rejectionReason;

        private Double negotiatedPrice;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookingResponse {
        private Long id;
        private String bookingNumber;
        private Double quantity;
        private Double pricePerQuintal;
        private Double negotiatedPrice;
        private Double totalAmount;
        private Booking.BookingStatus status;
        private Booking.PaymentStatus paymentStatus;
        private String buyerMessage;
        private String farmerResponse;
        private String rejectionReason;
        private String deliveryAddress;
        private LocalDateTime expectedDeliveryDate;
        private LocalDateTime actualDeliveryDate;
        private LocalDateTime createdAt;

        // Crop Info
        private Long cropId;
        private String cropName;
        private String cropImage;

        // Farmer Info
        private Long farmerId;        // ← Farmer entity ID (existing)
        private Long farmerUserId;    // ✅ ADD THIS - User entity ID (for chat)
        private String farmerName;
        private String farmerPhone;
        private String farmerVillage;

        // Buyer Info
        private Long buyerId;         // ← Buyer entity ID (existing)
        private Long buyerUserId;     // ✅ ADD THIS - User entity ID (for chat)
        private String buyerName;
        private String buyerCompany;
        private String buyerPhone;
    }
}