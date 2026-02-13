package com.agri.controller;

import com.agri.dto.CropDTO.CropResponse;
import com.agri.entity.MandiPrice;
import com.agri.repository.CropRepository;
import com.agri.repository.MandiPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {
    
    private final CropRepository cropRepository;
    private final MandiPriceRepository mandiPriceRepository;
    
    @GetMapping("/crops")
    public ResponseEntity<List<CropResponse>> getPublicCrops() {
        var pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
        var crops = cropRepository.findAvailableCrops(pageable);
        
        var response = crops.stream().map(crop -> CropResponse.builder()
                .id(crop.getId())
                .cropName(crop.getCropName())
                .category(crop.getCategory())
                .quantity(crop.getQuantity())
                .availableQuantity(crop.getAvailableQuantity())
                .pricePerQuintal(crop.getPricePerQuintal())
                .qualityGrade(crop.getQualityGrade())
                .description(crop.getDescription())
                .imageUrl(crop.getImageUrl())
                .location(crop.getLocation())
                .isOrganic(crop.getIsOrganic())
                .createdAt(crop.getCreatedAt())
                .farmerName(crop.getFarmer().getUser().getName())
                .farmerVillage(crop.getFarmer().getVillage())
                .build()
        ).collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/mandi-prices")
    public ResponseEntity<List<MandiPrice>> getMandiPrices() {
        return ResponseEntity.ok(mandiPriceRepository.findAll());
    }
    
    @GetMapping("/mandi-prices/{cropName}")
    public ResponseEntity<List<MandiPrice>> getMandiPricesByCrop(@PathVariable String cropName) {
        return ResponseEntity.ok(mandiPriceRepository.findByCropName(cropName));
    }
    
    @GetMapping("/crop-names")
    public ResponseEntity<List<String>> getCropNames() {
        return ResponseEntity.ok(cropRepository.findDistinctCropNames());
    }
}