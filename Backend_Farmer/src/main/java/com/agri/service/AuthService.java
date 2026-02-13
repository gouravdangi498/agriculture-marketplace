package com.agri.service;

import com.agri.dto.AuthDTO.*;
import com.agri.entity.*;
import com.agri.repository.*;
import com.agri.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final FarmerRepository farmerRepository;
    private final BuyerRepository buyerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final NotificationService notificationService;
    
    @Transactional
    public AuthResponse registerFarmer(RegisterFarmerRequest request) {
        // Check if user exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone number already registered!");
        }
        
        // Create User
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.FARMER)
                .status(User.Status.APPROVED) // Farmers are auto-approved
                .build();
        
        user = userRepository.save(user);
        
        // Create Farmer Profile
        Farmer farmer = Farmer.builder()
                .user(user)
                .village(request.getVillage())
                .district(request.getDistrict())
                .state(request.getState())
                .pincode(request.getPincode())
                .landArea(request.getLandArea())
                .aadharNumber(request.getAadharNumber())
                .rating(0.0)
                .totalSales(0)
                .build();
        
        farmerRepository.save(farmer);
        
        // Generate Token
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .message("Farmer registered successfully!")
                .build();
    }
    
    @Transactional
    public AuthResponse registerBuyer(RegisterBuyerRequest request) {
        // Check if user exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone number already registered!");
        }
        
        // Create User with PENDING status - Admin approval required
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.BUYER)
                .status(User.Status.PENDING) // ⭐ Buyer needs admin approval
                .build();
        
        user = userRepository.save(user);
        
        // Create Buyer Profile
        Buyer buyer = Buyer.builder()
                .user(user)
                .companyName(request.getCompanyName())
                .companyAddress(request.getCompanyAddress())
                .gstNumber(request.getGstNumber())
                .licenseNumber(request.getLicenseNumber())
                .buyerType(request.getBuyerType())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .rating(0.0)
                .totalPurchases(0)
                .build();
        
        buyerRepository.save(buyer);
        
        // Notify admins about new buyer registration
        notificationService.notifyAdminsNewBuyerRegistration(buyer);
        
        return AuthResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .message("Registration successful! Please wait for admin approval.")
                .build();
    }
    
    public AuthResponse login(LoginRequest request) {
        // Find user
        User user = userRepository.findByEmailOrPhone(request.getEmailOrPhone(), request.getEmailOrPhone())
                .orElseThrow(() -> new RuntimeException("Invalid credentials!"));
        
        // Authenticate
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(), request.getPassword())
        );
        
        // ⭐ Check buyer approval status
        if (user.getRole() == User.Role.BUYER) {
            if (user.getStatus() == User.Status.PENDING) {
                return AuthResponse.builder()
                        .userId(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .status(user.getStatus())
                        .message("Your account is pending admin approval. Please wait.")
                        .build();
            }
            if (user.getStatus() == User.Status.REJECTED) {
                throw new RuntimeException("Your account has been rejected by admin.");
            }
            if (user.getStatus() == User.Status.BLOCKED) {
                throw new RuntimeException("Your account has been blocked. Contact admin.");
            }
        }
        
        // Check if user is blocked
        if (user.getStatus() == User.Status.BLOCKED) {
            throw new RuntimeException("Your account has been blocked!");
        }
        
        // Generate Token
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .message("Login successful!")
                .build();
    }
    
    public UserProfile getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        
        Object additionalInfo = null;
        
        if (user.getRole() == User.Role.FARMER) {
            additionalInfo = farmerRepository.findByUserId(userId).orElse(null);
        } else if (user.getRole() == User.Role.BUYER) {
            additionalInfo = buyerRepository.findByUserId(userId).orElse(null);
        }
        
        return UserProfile.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .status(user.getStatus())
                .profileImage(user.getProfileImage())
                .additionalInfo(additionalInfo)
                .build();
    }
}