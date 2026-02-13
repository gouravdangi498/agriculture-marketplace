package com.agri.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mandis")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mandi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String address;

    private String location;

    private String district;

    private String state;

    private Double latitude;

    private Double longitude;

    private String contactNumber;

    @Column(name = "is_active")
    private Boolean isActive = true;
}