package com.agri.repository;

import com.agri.entity.PriceAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {

    List<PriceAlert> findByFarmerIdAndActiveTrue(Long farmerId);

    List<PriceAlert> findByFarmerId(Long farmerId);

    List<PriceAlert> findByCropNameAndActiveTrue(String cropName);
}