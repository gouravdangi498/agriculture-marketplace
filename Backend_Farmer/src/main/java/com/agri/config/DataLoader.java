package com.agri.config;

import com.agri.entity.MandiPrice;
import com.agri.repository.MandiPriceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final MandiPriceRepository mandiPriceRepository;

    @Override
    public void run(String... args) throws Exception {
        loadMandiPrices();
    }

    private void loadMandiPrices() {
        if (mandiPriceRepository.count() == 0) {
            log.info("Loading sample mandi prices...");

            // Wheat
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Wheat")
                    .mandiName("Azadpur Mandi")
                    .state("Delhi")
                    .district("North Delhi")
                    .minimumPrice(2000.0)
                    .maximumPrice(2500.0)
                    .modalPrice(2200.0)
                    .priceDate(LocalDate.now())
                    .build());

            // Rice
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Rice (Basmati)")
                    .mandiName("Karnal Mandi")
                    .state("Haryana")
                    .district("Karnal")
                    .minimumPrice(3200.0)
                    .maximumPrice(4000.0)
                    .modalPrice(3600.0)
                    .priceDate(LocalDate.now())
                    .build());

            // Tomato
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Tomato")
                    .mandiName("Vashi Market")
                    .state("Maharashtra")
                    .district("Mumbai")
                    .minimumPrice(1500.0)
                    .maximumPrice(2500.0)
                    .modalPrice(2000.0)
                    .priceDate(LocalDate.now())
                    .build());

            // Onion
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Onion")
                    .mandiName("Lasalgaon Mandi")
                    .state("Maharashtra")
                    .district("Nashik")
                    .minimumPrice(1200.0)
                    .maximumPrice(1800.0)
                    .modalPrice(1500.0)
                    .priceDate(LocalDate.now())
                    .build());

            // Potato
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Potato")
                    .mandiName("Agra Mandi")
                    .state("Uttar Pradesh")
                    .district("Agra")
                    .minimumPrice(800.0)
                    .maximumPrice(1200.0)
                    .modalPrice(1000.0)
                    .priceDate(LocalDate.now())
                    .build());

            // Cotton
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Cotton")
                    .mandiName("Rajkot Mandi")
                    .state("Gujarat")
                    .district("Rajkot")
                    .minimumPrice(5500.0)
                    .maximumPrice(6500.0)
                    .modalPrice(6000.0)
                    .priceDate(LocalDate.now())
                    .build());

            // Soybean
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Soybean")
                    .mandiName("Indore Mandi")
                    .state("Madhya Pradesh")
                    .district("Indore")
                    .minimumPrice(4000.0)
                    .maximumPrice(4800.0)
                    .modalPrice(4400.0)
                    .priceDate(LocalDate.now())
                    .build());

            // Maize
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Maize")
                    .mandiName("Davangere Mandi")
                    .state("Karnataka")
                    .district("Davangere")
                    .minimumPrice(1800.0)
                    .maximumPrice(2200.0)
                    .modalPrice(2000.0)
                    .priceDate(LocalDate.now())
                    .build());

            // Sugarcane
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Sugarcane")
                    .mandiName("Muzaffarnagar Mandi")
                    .state("Uttar Pradesh")
                    .district("Muzaffarnagar")
                    .minimumPrice(300.0)
                    .maximumPrice(400.0)
                    .modalPrice(350.0)
                    .priceDate(LocalDate.now())
                    .build());

            // Chana (Gram)
            mandiPriceRepository.save(MandiPrice.builder()
                    .cropName("Chana (Gram)")
                    .mandiName("Jaipur Mandi")
                    .state("Rajasthan")
                    .district("Jaipur")
                    .minimumPrice(4500.0)
                    .maximumPrice(5200.0)
                    .modalPrice(4800.0)
                    .priceDate(LocalDate.now())
                    .build());

            log.info("✅ Sample mandi prices loaded: 10 records");
        } else {
            log.info("Mandi prices already exist: {} records", mandiPriceRepository.count());
        }
    }
}