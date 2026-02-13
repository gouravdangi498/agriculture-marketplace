package com.agri.service;

import com.agri.dto.BookingDTO.*;
import com.agri.dto.CropDTO.*;
import com.agri.entity.*;
import com.agri.repository.*;
import lombok.RequiredArgsConstructor;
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
public class BuyerService {
    
    private final BuyerRepository buyerRepository;
    private final CropRepository cropRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    
    public Buyer getBuyerByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        
        // ⭐ Check if buyer is approved
        if (user.getStatus() != User.Status.APPROVED) {
            throw new RuntimeException("Your account is not approved yet. Please wait for admin approval.");
        }
        
        return buyerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Buyer profile not found!"));
    }
    
    // ==================== CROP BROWSING ====================
    
    public Page<CropResponse> searchCrops(CropSearchRequest request) {
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 10;
        
        String sortBy = request.getSortBy() != null ? request.getSortBy() : "createdAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(request.getSortOrder()) 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        Page<Crop> crops = cropRepository.searchCrops(
                request.getCropName(),
                request.getCategory(),
                request.getMinPrice(),
                request.getMaxPrice(),
                request.getLocation(),
                request.getIsOrganic(),
                pageable
        );
        
        return crops.map(this::mapToCropResponse);
    }
    
    public List<CropResponse> getAvailableCrops() {
        Pageable pageable = PageRequest.of(0, 50, Sort.by(Sort.Direction.DESC, "createdAt"));
        return cropRepository.findAvailableCrops(pageable).stream()
                .map(this::mapToCropResponse)
                .collect(Collectors.toList());
    }
    
    public CropResponse getCropDetails(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new RuntimeException("Crop not found!"));
        
        // Increment view count
        crop.setViewCount(crop.getViewCount() + 1);
        cropRepository.save(crop);
        
        return mapToCropResponse(crop);
    }
    
    // ==================== BOOKING MANAGEMENT ====================
    
    @Transactional
    public BookingResponse createBooking(Long userId, CreateBookingRequest request) {
        Buyer buyer = getBuyerByUserId(userId);
        
        Crop crop = cropRepository.findById(request.getCropId())
                .orElseThrow(() -> new RuntimeException("Crop not found!"));
        
        // Validate
        if (crop.getStatus() != Crop.CropStatus.AVAILABLE && 
            crop.getStatus() != Crop.CropStatus.PARTIALLY_SOLD) {
            throw new RuntimeException("This crop is not available for booking!");
        }
        
        if (request.getQuantity() > crop.getAvailableQuantity()) {
            throw new RuntimeException("Requested quantity exceeds available quantity!");
        }
        
        // Create booking
        Booking booking = Booking.builder()
                .buyer(buyer)
                .farmer(crop.getFarmer())
                .crop(crop)
                .quantity(request.getQuantity())
                .pricePerQuintal(crop.getPricePerQuintal())
                .totalAmount(request.getQuantity() * crop.getPricePerQuintal())
                .status(Booking.BookingStatus.PENDING)
                .paymentStatus(Booking.PaymentStatus.PENDING)
                .buyerMessage(request.getMessage())
                .deliveryAddress(request.getDeliveryAddress())
                .expectedDeliveryDate(request.getExpectedDeliveryDate())
                .build();
        
        if (request.getOfferedPrice() != null && crop.getIsNegotiable()) {
            booking.setNegotiatedPrice(request.getOfferedPrice());
        }
        
        booking = bookingRepository.save(booking);
        
        // Send notification to farmer
        notificationService.notifyNewBookingRequest(booking);
        
        return mapToBookingResponse(booking);
    }
    
    public List<BookingResponse> getMyBookings(Long userId) {
        Buyer buyer = getBuyerByUserId(userId);
        
        return bookingRepository.findByBuyerId(buyer.getId()).stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }
    
    public BookingResponse getBookingDetails(Long userId, Long bookingId) {
        Buyer buyer = getBuyerByUserId(userId);
        
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found!"));
        
        if (!booking.getBuyer().getId().equals(buyer.getId())) {
            throw new RuntimeException("You don't have permission to view this booking!");
        }
        
        return mapToBookingResponse(booking);
    }
    
    @Transactional
    public BookingResponse cancelBooking(Long userId, Long bookingId) {
        Buyer buyer = getBuyerByUserId(userId);
        
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found!"));
        
        if (!booking.getBuyer().getId().equals(buyer.getId())) {
            throw new RuntimeException("You don't have permission to cancel this booking!");
        }
        
        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            throw new RuntimeException("Only pending bookings can be cancelled!");
        }
        
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking = bookingRepository.save(booking);
        
        // Notify farmer
        notificationService.notifyBookingStatusChange(booking);
        
        return mapToBookingResponse(booking);
    }
    
    // ==================== DASHBOARD STATS ====================
    
    public BuyerDashboardStats getDashboardStats(Long userId) {
        Buyer buyer = getBuyerByUserId(userId);
        
        List<Booking> bookings = bookingRepository.findByBuyerId(buyer.getId());
        
        long totalOrders = bookings.size();
        long pendingOrders = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.PENDING)
                .count();
        long completedOrders = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED)
                .count();
        double totalSpent = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED)
                .mapToDouble(Booking::getTotalAmount)
                .sum();
        
        return BuyerDashboardStats.builder()
                .totalOrders(totalOrders)
                .pendingOrders(pendingOrders)
                .completedOrders(completedOrders)
                .totalSpent(totalSpent)
                .rating(buyer.getRating())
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
    
    private BookingResponse mapToBookingResponse(Booking booking) {
        Farmer farmer = booking.getFarmer();
        User farmerUser = farmer.getUser();
        
        Buyer buyer = booking.getBuyer();
        User buyerUser = buyer.getUser();
        
        return BookingResponse.builder()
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
    public static class BuyerDashboardStats {
        private Long totalOrders;
        private Long pendingOrders;
        private Long completedOrders;
        private Double totalSpent;
        private Double rating;
    }
}