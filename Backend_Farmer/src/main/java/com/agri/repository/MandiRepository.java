package com.agri.repository;

import com.agri.entity.Mandi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MandiRepository extends JpaRepository<Mandi, Long> {
    
    List<Mandi> findByIsActiveTrue();
    
    List<Mandi> findByState(String state);
    
    List<Mandi> findByDistrict(String district);
}