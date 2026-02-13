package com.agri.repository;

import com.agri.entity.Buyer;
import com.agri.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BuyerRepository extends JpaRepository<Buyer, Long> {
    
    Optional<Buyer> findByUser(User user);
    
    Optional<Buyer> findByUserId(Long userId);
    
    
    List<Buyer> findByBuyerType(Buyer.BuyerType buyerType);
    
    List<Buyer> findByCity(String city);
    
    List<Buyer> findByState(String state);
    
    @Query("SELECT b FROM Buyer b WHERE b.user.status = ?1")
    List<Buyer> findByUserStatus(User.Status status);
    
    @Query("SELECT b FROM Buyer b WHERE b.user.status = 'PENDING'")
    List<Buyer> findPendingBuyers();
}