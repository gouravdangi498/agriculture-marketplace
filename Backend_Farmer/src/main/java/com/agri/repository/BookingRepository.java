package com.agri.repository;

import com.agri.entity.Booking;
import com.agri.entity.Buyer;
import com.agri.entity.Farmer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
	List<Booking> findByBuyerIdAndFarmerId(Long buyerId, Long farmerId);
    Optional<Booking> findByBookingNumber(String bookingNumber);
    
    List<Booking> findByBuyer(Buyer buyer);
    
    List<Booking> findByBuyerId(Long buyerId);
    
    List<Booking> findByFarmer(Farmer farmer);
    
    List<Booking> findByFarmerId(Long farmerId);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    Page<Booking> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);
    
    Page<Booking> findByFarmerIdOrderByCreatedAtDesc(Long farmerId, Pageable pageable);
    
    @Query("SELECT b FROM Booking b WHERE b.farmer.id = ?1 AND b.status = ?2")
    List<Booking> findByFarmerIdAndStatus(Long farmerId, Booking.BookingStatus status);
    
    @Query("SELECT b FROM Booking b WHERE b.buyer.id = ?1 AND b.status = ?2")
    List<Booking> findByBuyerIdAndStatus(Long buyerId, Booking.BookingStatus status);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = ?1")
    Long countByStatus(Booking.BookingStatus status);
    
    @Query("SELECT SUM(b.totalAmount) FROM Booking b WHERE b.status = 'COMPLETED'")
    Double getTotalRevenue();
    
    @Query("SELECT b FROM Booking b WHERE b.createdAt BETWEEN ?1 AND ?2")
    List<Booking> findBookingsBetweenDates(LocalDateTime start, LocalDateTime end);
}