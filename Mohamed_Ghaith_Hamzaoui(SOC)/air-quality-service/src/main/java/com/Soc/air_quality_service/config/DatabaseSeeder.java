package com.Soc.air_quality_service.config;

import com.Soc.air_quality_service.domain.AQIMeasurement;
import com.Soc.air_quality_service.domain.PollutantMeasurement;
import com.Soc.air_quality_service.domain.Zone;
import com.Soc.air_quality_service.repository.AQIMeasurementRepository;
import com.Soc.air_quality_service.repository.PollutantMeasurementRepository;
import com.Soc.air_quality_service.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Database seeder for Air Quality Service.
 * Seeds the database with zones, AQI measurements, and pollutant data on startup.
 * Only runs if the database is empty to prevent duplicate data.
 */
@Component
@RequiredArgsConstructor
@Transactional
public class DatabaseSeeder implements CommandLineRunner {

    private final ZoneRepository zoneRepository;
    private final AQIMeasurementRepository aqiMeasurementRepository;
    private final PollutantMeasurementRepository pollutantMeasurementRepository;
    private final Random random = new Random();

    @Override
    public void run(String... args) {
        // Check if database already has data
        if (zoneRepository.count() > 0) {
            System.out.println("✓ Database already contains data. Skipping air quality seeding.");
            return;
        }

        System.out.println("⚙ Starting air quality database seeding...");
        
        // Seed zones first
        List<Zone> zones = seedZones();
        System.out.println("✓ Seeded " + zones.size() + " zones");

        // Seed AQI measurements for each zone
        seedAQIMeasurements(zones);
        System.out.println("✓ Seeded AQI measurements");

        // Seed pollutant measurements for each zone
        seedPollutantMeasurements(zones);
        System.out.println("✓ Seeded pollutant measurements");

        System.out.println("✓ Air quality database seeded successfully!");
    }

    /**
     * Seeds zones with Tunisian cities
     */
    private List<Zone> seedZones() {
        List<Zone> zones = Arrays.asList(
            createZone("ZONE-TUN-001", "Tunis Centre", 36.8065, 10.1815),
            createZone("ZONE-TUN-002", "La Marsa", 36.8769, 10.3253),
            createZone("ZONE-TUN-003", "Ariana", 36.8625, 10.1956),
            createZone("ZONE-TUN-004", "Ben Arous", 36.7469, 10.2358),
            createZone("ZONE-TUN-005", "Manouba", 36.8103, 10.0958),
            createZone("ZONE-TUN-006", "La Goulette", 36.8189, 10.3050),
            createZone("ZONE-TUN-007", "Le Bardo", 36.8092, 10.1375),
            createZone("ZONE-TUN-008", "Carthage", 36.8547, 10.3325),
            createZone("ZONE-SFS-001", "Sfax Centre", 34.7406, 10.7603),
            createZone("ZONE-SUS-001", "Sousse Centre", 35.8254, 10.6370),
            createZone("ZONE-BIZ-001", "Bizerte", 37.2744, 9.8739),
            createZone("ZONE-GAB-001", "Gabès", 33.8815, 10.0982),
            createZone("ZONE-KAI-001", "Kairouan", 35.6719, 10.1005),
            createZone("ZONE-NAB-001", "Nabeul", 36.4511, 10.7356),
            createZone("ZONE-MED-001", "Médenine", 33.3549, 10.5055)
        );

        return zoneRepository.saveAll(zones);
    }

    /**
     * Creates a zone with the given parameters
     */
    private Zone createZone(String code, String name, double latitude, double longitude) {
        return Zone.builder()
                .zoneCode(code)
                .zoneName(name)
                .latitude(BigDecimal.valueOf(latitude))
                .longitude(BigDecimal.valueOf(longitude))
                .build();
    }

    /**
     * Seeds AQI measurements for zones with varied data
     */
    private void seedAQIMeasurements(List<Zone> zones) {
        LocalDateTime now = LocalDateTime.now();
        
        for (Zone zone : zones) {
            // Create measurements for the last 7 days
            for (int daysAgo = 0; daysAgo < 7; daysAgo++) {
                LocalDateTime measurementTime = now.minusDays(daysAgo)
                        .withHour(12) // Noon measurement
                        .withMinute(0)
                        .withSecond(0);

                // Generate realistic AQI values based on zone type
                int aqiValue = generateRealisticAQI(zone.getZoneName());
                String healthLevel = AQIMeasurement.determineHealthLevel(aqiValue);

                AQIMeasurement measurement = AQIMeasurement.builder()
                        .zone(zone)
                        .aqiValue(aqiValue)
                        .healthLevel(healthLevel)
                        .measurementTime(measurementTime)
                        .build();

                aqiMeasurementRepository.save(measurement);
            }

            // Add some hourly measurements for today
            for (int hour = 0; hour < 24; hour += 3) { // Every 3 hours
                LocalDateTime measurementTime = now.withHour(hour)
                        .withMinute(0)
                        .withSecond(0);

                int aqiValue = generateRealisticAQI(zone.getZoneName());
                String healthLevel = AQIMeasurement.determineHealthLevel(aqiValue);

                AQIMeasurement measurement = AQIMeasurement.builder()
                        .zone(zone)
                        .aqiValue(aqiValue)
                        .healthLevel(healthLevel)
                        .measurementTime(measurementTime)
                        .build();

                aqiMeasurementRepository.save(measurement);
            }
        }
    }

    /**
     * Seeds pollutant measurements for zones
     */
    private void seedPollutantMeasurements(List<Zone> zones) {
        LocalDateTime now = LocalDateTime.now();
        List<String> pollutantTypes = Arrays.asList("PM2.5", "PM10", "NO2", "CO2", "O3");

        for (Zone zone : zones) {
            // Create measurements for the last 7 days
            for (int daysAgo = 0; daysAgo < 7; daysAgo++) {
                LocalDateTime measurementTime = now.minusDays(daysAgo)
                        .withHour(12)
                        .withMinute(0)
                        .withSecond(0);

                // Create a measurement for each pollutant type
                for (String pollutantType : pollutantTypes) {
                    PollutantMeasurement measurement = createPollutantMeasurement(
                            zone, pollutantType, measurementTime
                    );
                    pollutantMeasurementRepository.save(measurement);
                }
            }

            // Add hourly measurements for today
            for (int hour = 0; hour < 24; hour += 6) { // Every 6 hours
                LocalDateTime measurementTime = now.withHour(hour)
                        .withMinute(0)
                        .withSecond(0);

                for (String pollutantType : pollutantTypes) {
                    PollutantMeasurement measurement = createPollutantMeasurement(
                            zone, pollutantType, measurementTime
                    );
                    pollutantMeasurementRepository.save(measurement);
                }
            }
        }
    }

    /**
     * Creates a pollutant measurement with realistic values
     */
    private PollutantMeasurement createPollutantMeasurement(Zone zone, String pollutantType, 
                                                           LocalDateTime measurementTime) {
        BigDecimal concentration;
        String unit;

        // Generate realistic concentrations based on pollutant type
        switch (pollutantType) {
            case "PM2.5":
                concentration = BigDecimal.valueOf(5 + random.nextDouble() * 50); // 5-55 µg/m³
                unit = "µg/m³";
                break;
            case "PM10":
                concentration = BigDecimal.valueOf(10 + random.nextDouble() * 100); // 10-110 µg/m³
                unit = "µg/m³";
                break;
            case "NO2":
                concentration = BigDecimal.valueOf(10 + random.nextDouble() * 80); // 10-90 µg/m³
                unit = "µg/m³";
                break;
            case "CO2":
                concentration = BigDecimal.valueOf(350 + random.nextDouble() * 150); // 350-500 ppm
                unit = "ppm";
                break;
            case "O3":
                concentration = BigDecimal.valueOf(20 + random.nextDouble() * 100); // 20-120 µg/m³
                unit = "µg/m³";
                break;
            default:
                concentration = BigDecimal.valueOf(random.nextDouble() * 50);
                unit = "µg/m³";
        }

        // Round to 2 decimal places
        concentration = concentration.setScale(2, BigDecimal.ROUND_HALF_UP);

        return PollutantMeasurement.builder()
                .zone(zone)
                .pollutantType(pollutantType)
                .concentration(concentration)
                .unit(unit)
                .measurementTime(measurementTime)
                .build();
    }

    /**
     * Generates realistic AQI values based on zone characteristics
     */
    private int generateRealisticAQI(String zoneName) {
        int baseAQI;
        int variance;

        // Industrial/Urban areas have higher AQI
        if (zoneName.contains("Centre") || zoneName.contains("Sfax") || zoneName.contains("Ben Arous")) {
            baseAQI = 80;  // Moderate to Unhealthy for Sensitive Groups
            variance = 40;
        }
        // Coastal/Residential areas have better air quality
        else if (zoneName.contains("Marsa") || zoneName.contains("Carthage") || zoneName.contains("Bizerte")) {
            baseAQI = 40;  // Good to Moderate
            variance = 30;
        }
        // Average zones
        else {
            baseAQI = 60;  // Moderate
            variance = 35;
        }

        // Add some randomness
        int aqiValue = baseAQI + random.nextInt(variance) - variance / 2;

        // Ensure AQI is in valid range (0-500)
        return Math.max(0, Math.min(500, aqiValue));
    }
}
