package com.agri.service;

import com.agri.dto.CropDTO.*;
import com.agri.entity.*;
import com.agri.repository.*;
import lombok.RequiredArgsConstructor;
import com.agri.dto.BuyerDTO.BuyerListResponse;
import com.agri.entity.Buyer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FarmerService {
    
    private final FarmerRepository farmerRepository;
    private final CropRepository cropRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final BuyerRepository  buyerRepository;
    private final NotificationService notificationService;
    
    
    public List<BuyerListResponse> getBuyersWhoBookedFromMe(Long userId) {
        Farmer farmer = getFarmerByUserId(userId);
        
        // Get all bookings for this farmer
        List<Booking> myBookings = bookingRepository.findByFarmerId(farmer.getId());
        
        // Extract unique buyers from bookings
        return myBookings.stream()
                .map(Booking::getBuyer)
                .distinct()
                .map(buyer -> mapToBuyerListResponse(buyer, farmer.getId()))
                .collect(Collectors.toList());
    }

    /**
     * Get all active/approved buyers in the system
     */
    public List<BuyerListResponse> getAllActiveBuyers(Long userId) {
        Farmer farmer = getFarmerByUserId(userId);
        
        List<Buyer> buyers = buyerRepository.findByUserStatus(User.Status.APPROVED);
        
        return buyers.stream()
                .map(buyer -> mapToBuyerListResponse(buyer, farmer.getId()))
                .collect(Collectors.toList());
    }

    /**
     * Get buyer details by ID
     */
    public BuyerListResponse getBuyerDetails(Long userId, Long buyerId) {
        Farmer farmer = getFarmerByUserId(userId);
        
        Buyer buyer = buyerRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found!"));
        
        return mapToBuyerListResponse(buyer, farmer.getId());
    }

    /**
     * Helper method to map Buyer entity to BuyerListResponse
     */
    private BuyerListResponse mapToBuyerListResponse(Buyer buyer, Long farmerId) {
        User buyerUser = buyer.getUser();
        
        // Calculate stats for this farmer-buyer relationship
        List<Booking> buyerBookings = bookingRepository.findByBuyerIdAndFarmerId(buyer.getId(), farmerId);
        
        int totalBookingsWithFarmer = buyerBookings.size();
        double totalAmountSpent = buyerBookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED)
                .mapToDouble(Booking::getTotalAmount)
                .sum();
        
        return BuyerListResponse.builder()
                .id(buyer.getId())
                .userId(buyerUser.getId())
                .name(buyerUser.getName())
                .email(buyerUser.getEmail())
                .phone(buyerUser.getPhone())
                .companyName(buyer.getCompanyName())
                .companyAddress(buyer.getCompanyAddress())
                .gstNumber(buyer.getGstNumber())
                .licenseNumber(buyer.getLicenseNumber())
                .buyerType(buyer.getBuyerType())
                .city(buyer.getCity())
                .state(buyer.getState())
                .pincode(buyer.getPincode())
                .rating(buyer.getRating())
                .totalPurchases(buyer.getTotalPurchases())
                .status(buyerUser.getStatus().name())
                .createdAt(buyerUser.getCreatedAt())
                .totalBookingsWithFarmer(totalBookingsWithFarmer)
                .totalAmountSpent(totalAmountSpent)
                .build();
    }
    
    public Farmer getFarmerByUserId(Long userId) {
        return farmerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Farmer profile not found!"));
    }
    
    // ==================== CROP MANAGEMENT ====================
    
    @Transactional
    public CropResponse addCrop(Long userId, CreateCropRequest request) {
        Farmer farmer = getFarmerByUserId(userId);
        
        Crop crop = Crop.builder()
                .farmer(farmer)
                .cropName(request.getCropName())
                .category(request.getCategory())
                .quantity(request.getQuantity())
                .availableQuantity(request.getQuantity())
                .pricePerQuintal(request.getPricePerQuintal())
                .minimumPrice(request.getMinimumPrice())
                .maximumPrice(request.getMaximumPrice())
                .qualityGrade(request.getQualityGrade())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .harvestDate(request.getHarvestDate())
                .expiryDate(request.getExpiryDate())
                .location(request.getLocation() != null ? request.getLocation() : farmer.getVillage())
                .isOrganic(request.getIsOrganic())
                .isNegotiable(request.getIsNegotiable())
                .status(Crop.CropStatus.AVAILABLE)
                .build();
        
        crop = cropRepository.save(crop);
        
        return mapToCropResponse(crop);
    }
    
    @Transactional
    public CropResponse updateCrop(Long userId, Long cropId, UpdateCropRequest request) {
        Farmer farmer = getFarmerByUserId(userId);
        
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new RuntimeException("Crop not found!"));
        
        // Verify ownership
        if (!crop.getFarmer().getId().equals(farmer.getId())) {
            throw new RuntimeException("You don't have permission to update this crop!");
        }
        
        // Update fields
        if (request.getCropName() != null) crop.setCropName(request.getCropName());
        if (request.getCategory() != null) crop.setCategory(request.getCategory());
        if (request.getQuantity() != null) {
            crop.setQuantity(request.getQuantity());
            crop.setAvailableQuantity(request.getQuantity());
        }
        if (request.getPricePerQuintal() != null) crop.setPricePerQuintal(request.getPricePerQuintal());
        if (request.getMinimumPrice() != null) crop.setMinimumPrice(request.getMinimumPrice());
        if (request.getMaximumPrice() != null) crop.setMaximumPrice(request.getMaximumPrice());
        if (request.getQualityGrade() != null) crop.setQualityGrade(request.getQualityGrade());
        if (request.getDescription() != null) crop.setDescription(request.getDescription());
        if (request.getImageUrl() != null) crop.setImageUrl(request.getImageUrl());
        if (request.getHarvestDate() != null) crop.setHarvestDate(request.getHarvestDate());
        if (request.getExpiryDate() != null) crop.setExpiryDate(request.getExpiryDate());
        if (request.getLocation() != null) crop.setLocation(request.getLocation());
        if (request.getIsOrganic() != null) crop.setIsOrganic(request.getIsOrganic());
        if (request.getIsNegotiable() != null) crop.setIsNegotiable(request.getIsNegotiable());
        if (request.getStatus() != null) crop.setStatus(request.getStatus());
        
        crop = cropRepository.save(crop);
        
        return mapToCropResponse(crop);
    }
    
    public void deleteCrop(Long userId, Long cropId) {
        Farmer farmer = getFarmerByUserId(userId);
        
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new RuntimeException("Crop not found!"));
        
        if (!crop.getFarmer().getId().equals(farmer.getId())) {
            throw new RuntimeException("You don't have permission to delete this crop!");
        }
        
        cropRepository.delete(crop);
    }
    
    public List<CropResponse> getMyCrops(Long userId) {
        Farmer farmer = getFarmerByUserId(userId);
        
        return cropRepository.findByFarmerId(farmer.getId()).stream()
                .map(this::mapToCropResponse)
                .collect(Collectors.toList());
    }
    
    public CropResponse getCropById(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new RuntimeException("Crop not found!"));
        
        // Increment view count
        crop.setViewCount(crop.getViewCount() + 1);
        cropRepository.save(crop);
        
        return mapToCropResponse(crop);
    }
    
    // ==================== BOOKING MANAGEMENT ====================
    
    public List<com.agri.dto.BookingDTO.BookingResponse> getMyBookings(Long userId) {
        Farmer farmer = getFarmerByUserId(userId);
        
        return bookingRepository.findByFarmerId(farmer.getId()).stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }
    
    public List<com.agri.dto.BookingDTO.BookingResponse> getPendingBookings(Long userId) {
        Farmer farmer = getFarmerByUserId(userId);
        
        return bookingRepository.findByFarmerIdAndStatus(farmer.getId(), Booking.BookingStatus.PENDING).stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public com.agri.dto.BookingDTO.BookingResponse updateBookingStatus(
            Long userId, 
            Long bookingId, 
            com.agri.dto.BookingDTO.UpdateBookingStatusRequest request) {
        
        Farmer farmer = getFarmerByUserId(userId);
        
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found!"));
        
        if (!booking.getFarmer().getId().equals(farmer.getId())) {
            throw new RuntimeException("You don't have permission to update this booking!");
        }
        
        booking.setStatus(request.getStatus());
        
        if (request.getResponse() != null) {
            booking.setFarmerResponse(request.getResponse());
        }
        
        if (request.getRejectionReason() != null) {
            booking.setRejectionReason(request.getRejectionReason());
        }
        
        if (request.getNegotiatedPrice() != null) {
            booking.setNegotiatedPrice(request.getNegotiatedPrice());
        }
        
        // Update crop quantity if accepted
        if (request.getStatus() == Booking.BookingStatus.ACCEPTED) {
            Crop crop = booking.getCrop();
            double newAvailable = crop.getAvailableQuantity() - booking.getQuantity();
            crop.setAvailableQuantity(Math.max(0, newAvailable));
            
            if (crop.getAvailableQuantity() == 0) {
                crop.setStatus(Crop.CropStatus.SOLD_OUT);
            } else if (newAvailable < crop.getQuantity()) {
                crop.setStatus(Crop.CropStatus.PARTIALLY_SOLD);
            }
            
            cropRepository.save(crop);
        }
        
        booking = bookingRepository.save(booking);
        
        // Send notification to buyer
        notificationService.notifyBookingStatusChange(booking);
        
        return mapToBookingResponse(booking);
    }
    
    // ==================== DASHBOARD STATS ====================
    
    public FarmerDashboardStats getDashboardStats(Long userId) {
        Farmer farmer = getFarmerByUserId(userId);
        
        List<Crop> crops = cropRepository.findByFarmerId(farmer.getId());
        List<Booking> bookings = bookingRepository.findByFarmerId(farmer.getId());
        
        long totalCrops = crops.size();
        long availableCrops = crops.stream()
                .filter(c -> c.getStatus() == Crop.CropStatus.AVAILABLE)
                .count();
        long pendingBookings = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.PENDING)
                .count();
        long completedBookings = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED)
                .count();
        double totalEarnings = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED)
                .mapToDouble(Booking::getTotalAmount)
                .sum();
        
        return FarmerDashboardStats.builder()
                .totalCrops(totalCrops)
                .availableCrops(availableCrops)
                .pendingBookings(pendingBookings)
                .completedBookings(completedBookings)
                .totalEarnings(totalEarnings)
                .rating(farmer.getRating())
                .build();
    }
    
    // ==================== HELPER METHODS ====================
    
    private CropResponse mapToCropResponse(Crop crop) {
        Farmer farmer = crop.getFarmer();
        User farmerUser = farmer.getUser(); // ✅ Get the User entity
        
        return CropResponse.builder()
                .id(crop.getId())
                .cropName(crop.getCropName())
                .category(crop.getCategory())
                .quantity(crop.getQuantity())
                .availableQuantity(crop.getAvailableQuantity())
                .pricePerQuintal(crop.getPricePerQuintal())
                .minimumPrice(crop.getMinimumPrice())
                .maximumPrice(crop.getMaximumPrice())
                .qualityGrade(crop.getQualityGrade())
                .description(crop.getDescription())
                .imageUrl(crop.getImageUrl())
                .harvestDate(crop.getHarvestDate())
                .expiryDate(crop.getExpiryDate())
                .status(crop.getStatus())
                .location(crop.getLocation())
                .isOrganic(crop.getIsOrganic())
                .isNegotiable(crop.getIsNegotiable())
                .viewCount(crop.getViewCount())
                .createdAt(crop.getCreatedAt())
                
                // ✅ UPDATED: Add both farmerId and farmerUserId
                .farmerId(farmer.getId())              // Farmer entity ID
                .farmerUserId(farmerUser.getId())      // ✅ User entity ID (for chat)
                
                .farmerName(farmerUser.getName())
                .farmerPhone(farmerUser.getPhone())
                .farmerVillage(farmer.getVillage())
                .farmerRating(farmer.getRating())
                .build();
    }
    
    private com.agri.dto.BookingDTO.BookingResponse mapToBookingResponse(Booking booking) {
        Farmer farmer = booking.getFarmer();
        User farmerUser = farmer.getUser();
        
        Buyer buyer = booking.getBuyer();
        User buyerUser = buyer.getUser();
        
        return com.agri.dto.BookingDTO.BookingResponse.builder()
                .id(booking.getId())
                .bookingNumber(booking.getBookingNumber())
                .quantity(booking.getQuantity())
                .pricePerQuintal(booking.getPricePerQuintal())
                .negotiatedPrice(booking.getNegotiatedPrice())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .paymentStatus(booking.getPaymentStatus())
                .buyerMessage(booking.getBuyerMessage())
                .farmerResponse(booking.getFarmerResponse())
                .rejectionReason(booking.getRejectionReason())
                .deliveryAddress(booking.getDeliveryAddress())
                .expectedDeliveryDate(booking.getExpectedDeliveryDate())
                .actualDeliveryDate(booking.getActualDeliveryDate())
                .createdAt(booking.getCreatedAt())
                
                // Crop Info
                .cropId(booking.getCrop().getId())
                .cropName(booking.getCrop().getCropName())
                .cropImage(booking.getCrop().getImageUrl())
                
                // ✅ UPDATED: Add both farmerId and farmerUserId
                .farmerId(farmer.getId())              // Farmer entity ID
                .farmerUserId(farmerUser.getId())      // ✅ User entity ID (for chat)
                .farmerName(farmerUser.getName())
                .farmerPhone(farmerUser.getPhone())
                .farmerVillage(farmer.getVillage())
                
                // ✅ UPDATED: Add both buyerId and buyerUserId
                .buyerId(buyer.getId())                // Buyer entity ID
                .buyerUserId(buyerUser.getId())        // ✅ User entity ID (for chat)
                .buyerName(buyerUser.getName())
                .buyerCompany(buyer.getCompanyName())
                .buyerPhone(buyerUser.getPhone())
                .build();
    }
    
    @lombok.Data
    @lombok.Builder
    public static class FarmerDashboardStats {
        private Long totalCrops;
        private Long availableCrops;
        private Long pendingBookings;
        private Long completedBookings;
        private Double totalEarnings;
        private Double rating;
    }
}