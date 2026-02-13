package com.agri.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String bookingNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private Buyer buyer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;
    
    @Column(nullable = false)
    private Double quantity;
    
    @Column(nullable = false)
    private Double pricePerQuintal;
    
    @Column(nullable = false)
    private Double totalAmount;
    
    private Double negotiatedPrice;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;
    
    @Column(length = 500)
    private String buyerMessage;
    
    @Column(length = 500)
    private String farmerResponse;
    
    @Column(length = 500)
    private String rejectionReason;
    
    private String deliveryAddress;
    
    private LocalDateTime expectedDeliveryDate;
    
    private LocalDateTime actualDeliveryDate;
    
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;
    
    private String paymentMethod;
    
    private String transactionId;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        bookingNumber = "BK" + System.currentTimeMillis();
        if (status == null) {
            status = BookingStatus.PENDING;
        }
        if (paymentStatus == null) {
            paymentStatus = PaymentStatus.PENDING;
        }
        totalAmount = quantity * pricePerQuintal;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        totalAmount = quantity * (negotiatedPrice != null ? negotiatedPrice : pricePerQuintal);
    }
    
    public enum BookingStatus {
        PENDING, ACCEPTED, REJECTED, CANCELLED, IN_PROGRESS, DELIVERED, COMPLETED
    }
    
    public enum PaymentStatus {
        PENDING, PARTIAL, COMPLETED, REFUNDED
    }
}