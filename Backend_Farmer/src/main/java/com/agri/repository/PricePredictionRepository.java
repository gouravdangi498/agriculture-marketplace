package com.agri.repository;

import com.agri.entity.PricePrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PricePredictionRepository extends JpaRepository<PricePrediction, Long> {
	 // ✅ ADD THIS METHOD - Find single prediction by crop name and date
    Optional<PricePrediction> findByCropNameAndPredictionDate(String cropName, LocalDate predictionDate);

    // Existing method - Check if exists
    boolean existsByCropNameAndPredictionDate(String cropName, LocalDate predictionDate);

    // Existing method - Find by date range
    List<PricePrediction> findByCropNameAndPredictionDateBetween(
        String cropName, 
        LocalDate startDate, 
        LocalDate endDate
    );

    // Existing method - Find latest prediction
    Optional<PricePrediction> findFirstByCropNameOrderByPredictionDateDesc(String cropName);

    // Existing method - Get upcoming predictions
    @Query("SELECT p FROM PricePrediction p WHERE p.cropName = :cropName AND p.predictionDate >= :fromDate ORDER BY p.predictionDate ASC")
    List<PricePrediction> getUpcomingPredictions(
        @Param("cropName") String cropName, 
        @Param("fromDate") LocalDate fromDate
    );
     //++++++++
    // Find predictions for a specific crop
    List<PricePrediction> findByCropNameOrderByPredictionDateDesc(String cropName);

    // Find predictions for a crop within date range
//    List<PricePrediction> findByCropNameAndPredictionDateBetween(
//            String cropName, 
//            LocalDate startDate, 
//            LocalDate endDate
//    );

    // Get latest prediction for a crop
   // Optional<PricePrediction> findFirstByCropNameOrderByPredictionDateDesc(String cropName);

    // Get predictions for next N days
//    @Query("SELECT p FROM PricePrediction p WHERE p.cropName = :cropName " +
//           "AND p.predictionDate >= :startDate " +
//           "ORDER BY p.predictionDate ASC")
//    List<PricePrediction> getUpcomingPredictions(
//            @Param("cropName") String cropName,
//            @Param("startDate") LocalDate startDate
//    );

    // Get all predictions for today
    List<PricePrediction> findByPredictionDate(LocalDate date);

    // Check if prediction exists for crop and date
   // boolean existsByCropNameAndPredictionDate(String cropName, LocalDate date);

    // Get prediction accuracy
    @Query("SELECT AVG(ABS(p.predictedPrice - p.actualPrice) / p.actualPrice * 100) " +
           "FROM PricePrediction p WHERE p.actualPrice IS NOT NULL AND p.cropName = :cropName")
    Double getAveragePredictionAccuracy(@Param("cropName") String cropName);

    // Get distinct crop names with predictions
    @Query("SELECT DISTINCT p.cropName FROM PricePrediction p")
    List<String> findDistinctCropNames();
}