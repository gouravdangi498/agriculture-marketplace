package com.agri.repository;

import com.agri.entity.MandiPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MandiPriceRepository extends JpaRepository<MandiPrice, Long> {
    
    List<MandiPrice> findByCropName(String cropName);
    
    List<MandiPrice> findByMandiName(String mandiName);
    
    List<MandiPrice> findByState(String state);
    
    List<MandiPrice> findByCropNameAndState(String cropName, String state);
    
    Optional<MandiPrice> findByCropNameAndMandiName(String cropName, String mandiName);
    
    @Query("SELECT mp FROM MandiPrice mp WHERE mp.cropName = ?1 ORDER BY mp.priceDate DESC")
    List<MandiPrice> findLatestPricesByCropName(String cropName);
    
    @Query("SELECT DISTINCT mp.cropName FROM MandiPrice mp")
    List<String> findDistinctCropNames();
    
    @Query("SELECT DISTINCT mp.mandiName FROM MandiPrice mp WHERE mp.state = ?1")
    List<String> findMandisByState(String state);
    
   // List<MandiPrice> findByPriceDate(LocalDate date);
    
 // Find prices by date
    List<MandiPrice> findByPriceDate(LocalDate date);

    // Find prices by crop name and date
    List<MandiPrice> findByCropNameAndPriceDate(String cropName, LocalDate date);

    // Find price history for a crop after a specific date
    List<MandiPrice> findByCropNameAndPriceDateAfterOrderByPriceDateAsc(String cropName, LocalDate startDate);

    // Find prices by crop name
  //  List<MandiPrice> findByCropName(String cropName);

    // Find prices by mandi name
   // List<MandiPrice> findByMandiName(String mandiName);

    // Find latest price for a specific mandi
    MandiPrice findTopByMandiNameOrderByPriceDateDesc(String mandiName);

    // Find latest prices (get most recent date's data)
    @Query("SELECT mp FROM MandiPrice mp WHERE mp.priceDate = (SELECT MAX(mp2.priceDate) FROM MandiPrice mp2)")
    List<MandiPrice> findLatestPrices();

    // Find distinct crop names
//    @Query("SELECT DISTINCT mp.cropName FROM MandiPrice mp")
//    List<String> findDistinctCropNames();

    // Find distinct mandi names
    @Query("SELECT DISTINCT mp.mandiName FROM MandiPrice mp")
    List<String> findDistinctMandiNames();

    // Find prices by state
 //   List<MandiPrice> findByState(String state);

    // Find prices by district
    List<MandiPrice> findByDistrict(String district);

    // Find prices by mandi name and crop name
    List<MandiPrice> findByMandiNameAndCropName(String mandiName, String cropName);
//    @Query("""
//    	       SELECT m FROM MandiPrice m
//    	       WHERE m.cropName = :cropName
//    	       AND m.date = (
//    	            SELECT MAX(m2.date)
//    	            FROM MandiPrice m2
//    	            WHERE m2.cropName = :cropName
//    	       )
//    	       """)
//    	List<MandiPrice> findLatestPricesByCrop(@Param("cropName") String cropName);

//=======
  //  List<MandiPrice> findByCropNameAndPriceDate(String cropName, LocalDate date);

 // Find by crop name ordered by date
// List<MandiPrice> findByCropNameAndPriceDateAfterOrderByPriceDateAsc(String cropName, LocalDate date);

 // Get latest prices for a specific crop
 @Query("SELECT m FROM MandiPrice m WHERE m.cropName = :cropName ORDER BY m.priceDate DESC")
 List<MandiPrice> findLatestPricesByCrop(@Param("cropName") String cropName);
    // Get average modal price for a crop
    @Query("SELECT AVG(mp.modalPrice) FROM MandiPrice mp WHERE mp.cropName = :cropName AND mp.priceDate BETWEEN :startDate AND :endDate")
    Double findAverageModalPriceByCropAndDateRange(
            @Param("cropName") String cropName,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}