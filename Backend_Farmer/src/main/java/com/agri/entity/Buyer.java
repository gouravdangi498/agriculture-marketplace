package com.agri.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "buyers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Buyer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
    
    @Column(nullable = false)
    private String companyName;
    
    private String companyAddress;
    
    private String gstNumber;
    
    private String licenseNumber;
    
    @Enumerated(EnumType.STRING)
    private BuyerType buyerType;
    
    private String city;
    
    private String state;
    
    private String pincode;
    
    private Double rating;
    
    private Integer totalPurchases;
    
    @OneToMany(mappedBy = "buyer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Booking> bookings;
    
    public enum BuyerType {
        TRADER, COMPANY, DEALER, RETAILER, WHOLESALER
    }
}