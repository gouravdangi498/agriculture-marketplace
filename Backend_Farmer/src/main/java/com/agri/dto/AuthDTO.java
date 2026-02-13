package com.agri.dto;

import com.agri.entity.Buyer;
import com.agri.entity.User;
import jakarta.validation.constraints.*;
import lombok.*;

public class AuthDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RegisterFarmerRequest {
        @NotBlank(message = "Name is required")
        private String name;
        
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;
        
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Invalid phone number")
        private String phone;
        
        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
        
        @NotBlank(message = "Village is required")
        private String village;
        
        private String district;
        private String state;
        private String pincode;
        private Double landArea;
        private String aadharNumber;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RegisterBuyerRequest {
        @NotBlank(message = "Name is required")
        private String name;
        
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;
        
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Invalid phone number")
        private String phone;
        
        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
        
        @NotBlank(message = "Company name is required")
        private String companyName;
        
        private String companyAddress;
        private String gstNumber;
        private String licenseNumber;
        private Buyer.BuyerType buyerType;
        private String city;
        private String state;
        private String pincode;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "Email or phone is required")
        private String emailOrPhone;
        
        @NotBlank(message = "Password is required")
        private String password;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuthResponse {
        private String token;
        private String refreshToken;
        private Long userId;
        private String name;
        private String email;
        private User.Role role;
        private User.Status status;
        private String message;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserProfile {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private User.Role role;
        private User.Status status;
        private String profileImage;
        private Object additionalInfo; // Farmer or Buyer specific info
    }
}