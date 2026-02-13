package com.agri.repository;

import com.agri.entity.Farmer;
import com.agri.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Long> {
    
    Optional<Farmer> findByUser(User user);
    
    Optional<Farmer> findByUserId(Long userId);
    
    List<Farmer> findByVillage(String village);
    
    List<Farmer> findByDistrict(String district);
    
    List<Farmer> findByState(String state);
    
    @Query("SELECT f FROM Farmer f WHERE f.user.status = ?1")
    List<Farmer> findByUserStatus(User.Status status);
    
    @Query("SELECT f FROM Farmer f ORDER BY f.rating DESC")
    List<Farmer> findTopRatedFarmers();
}