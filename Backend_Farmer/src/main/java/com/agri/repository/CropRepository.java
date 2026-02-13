package com.agri.repository;

import com.agri.entity.Crop;
import com.agri.entity.Farmer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CropRepository extends JpaRepository<Crop, Long>, JpaSpecificationExecutor<Crop> {
    
    List<Crop> findByFarmer(Farmer farmer);
    
    List<Crop> findByFarmerId(Long farmerId);
    
    List<Crop> findByStatus(Crop.CropStatus status);
    
    List<Crop> findByCategory(Crop.CropCategory category);
    
    List<Crop> findByCropNameContainingIgnoreCase(String cropName);
    
    @Query("SELECT c FROM Crop c WHERE c.status = 'AVAILABLE' ORDER BY c.createdAt DESC")
    Page<Crop> findAvailableCrops(Pageable pageable);
    
    @Query("SELECT c FROM Crop c WHERE c.status = 'AVAILABLE' AND " +
           "(:cropName IS NULL OR LOWER(c.cropName) LIKE LOWER(CONCAT('%', :cropName, '%'))) AND " +
           "(:category IS NULL OR c.category = :category) AND " +
           "(:minPrice IS NULL OR c.pricePerQuintal >= :minPrice) AND " +
           "(:maxPrice IS NULL OR c.pricePerQuintal <= :maxPrice) AND " +
           "(:location IS NULL OR LOWER(c.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:isOrganic IS NULL OR c.isOrganic = :isOrganic)")
    Page<Crop> searchCrops(
            @Param("cropName") String cropName,
            @Param("category") Crop.CropCategory category,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("location") String location,
            @Param("isOrganic") Boolean isOrganic,
            Pageable pageable
    );
    
    @Query("SELECT COUNT(c) FROM Crop c WHERE c.status = 'AVAILABLE'")
    Long countAvailableCrops();
    
    @Query("SELECT DISTINCT c.cropName FROM Crop c WHERE c.status = 'AVAILABLE'")
    List<String> findDistinctCropNames();
}