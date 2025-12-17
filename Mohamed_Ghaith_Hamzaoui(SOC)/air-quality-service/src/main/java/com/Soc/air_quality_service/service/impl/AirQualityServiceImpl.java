package com.Soc.air_quality_service.service.impl;

import com.Soc.air_quality_service.domain.AQIMeasurement;
import com.Soc.air_quality_service.domain.PollutantMeasurement;
import com.Soc.air_quality_service.domain.Zone;
import com.Soc.air_quality_service.domain.soap.AirQualityReport;
import com.Soc.air_quality_service.domain.soap.ComparisonResult;
import com.Soc.air_quality_service.domain.soap.PollutantData;
import com.Soc.air_quality_service.repository.AQIMeasurementRepository;
import com.Soc.air_quality_service.repository.PollutantMeasurementRepository;
import com.Soc.air_quality_service.repository.ZoneRepository;
import com.Soc.air_quality_service.service.AirQualityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AirQualityServiceImpl implements AirQualityService {

    private final ZoneRepository zoneRepository;
    private final AQIMeasurementRepository aqiMeasurementRepository;
    private final PollutantMeasurementRepository pollutantMeasurementRepository;

    @Override
    public AirQualityReport getAirQualityIndexByZone(String zoneName) {
        log.info("Récupération de l'AQI pour la zone: {}", zoneName);

        // Chercher la dernière mesure AQI pour cette zone
        Optional<AQIMeasurement> latestMeasurement =
                aqiMeasurementRepository.findFirstByZoneZoneNameOrderByMeasurementTimeDesc(zoneName);

        if (latestMeasurement.isEmpty()) {
            log.warn("Aucune donnée AQI trouvée pour la zone: {}", zoneName);
            // Retourner un rapport par défaut
            return createDefaultAirQualityReport(zoneName);
        }

        AQIMeasurement measurement = latestMeasurement.get();

        // Convertir en AirQualityReport (pour SOAP)
        AirQualityReport report = new AirQualityReport();
        report.setZoneName(zoneName);
        report.setAqiValue(measurement.getAqiValue());
        report.setHealthLevel(measurement.getHealthLevel());
        report.setTimestamp(measurement.getMeasurementTime());

        log.info("AQI trouvé: {} - Niveau: {}", measurement.getAqiValue(), measurement.getHealthLevel());
        return report;
    }

    @Override
    public List<PollutantData> getPollutantLevels(String zoneName, String dateFromStr, String dateToStr) {
        log.info("Récupération des polluants pour {} du {} au {}", zoneName, dateFromStr, dateToStr);
        // CORRECTION: Convertir les String en LocalDate d'abord
        LocalDate dateFrom = LocalDate.parse(dateFromStr);
        LocalDate dateTo = LocalDate.parse(dateToStr);

        // Convertir LocalDate en LocalDateTime
        LocalDateTime startTime = dateFrom.atStartOfDay();
        LocalDateTime endTime = dateTo.atTime(LocalTime.MAX);

        // Récupérer les mesures de polluants
        List<PollutantMeasurement> measurements =
                pollutantMeasurementRepository.findByZoneZoneNameAndMeasurementTimeBetween(zoneName, startTime, endTime);

        if (measurements.isEmpty()) {
            log.warn("Aucune donnée de polluant trouvée pour la zone: {}", zoneName);
            return createDefaultPollutantData(zoneName);
        }

        // Convertir en PollutantData (pour SOAP)
        List<PollutantData> result = new ArrayList<>();
        for (PollutantMeasurement measurement : measurements) {
            PollutantData data = new PollutantData();
            data.setPollutantType(measurement.getPollutantType());
            data.setConcentrationValue(measurement.getConcentration().floatValue());
            data.setUnit(measurement.getUnit());
            result.add(data);
        }

        log.info("{} polluants trouvés", result.size());
        return result;
    }

    @Override
    public ComparisonResult compareZones(String zoneA, String zoneB) {
        log.info("Comparaison des zones: {} vs {}", zoneA, zoneB);

        // Obtenir les rapports pour les deux zones
        AirQualityReport reportA = getAirQualityIndexByZone(zoneA);
        AirQualityReport reportB = getAirQualityIndexByZone(zoneB);

        // Créer le résultat de comparaison
        ComparisonResult result = new ComparisonResult();
        result.setZoneAReport(reportA);
        result.setZoneBReport(reportB);
        result.setComparisonSummary(generateComparisonSummary(reportA, reportB));

        log.info("Comparaison terminée");
        return result;
    }

    // Méthodes utilitaires privées
    private AirQualityReport createDefaultAirQualityReport(String zoneName) {
        AirQualityReport report = new AirQualityReport();
        report.setZoneName(zoneName);
        report.setAqiValue(0);
        report.setHealthLevel("Données non disponibles");
        report.setTimestamp(LocalDateTime.now());
        return report;
    }

    private List<PollutantData> createDefaultPollutantData(String zoneName) {
        List<PollutantData> defaultData = new ArrayList<>();

        // Polluants par défaut
        String[] pollutants = {"PM2.5", "PM10", "NO2", "CO2", "O3"};
        String[] units = {"µg/m³", "µg/m³", "µg/m³", "ppm", "µg/m³"};

        for (int i = 0; i < pollutants.length; i++) {
            PollutantData data = new PollutantData();
            data.setPollutantType(pollutants[i]);
            data.setConcentrationValue(0.0f);
            data.setUnit(units[i]);
            defaultData.add(data);
        }

        return defaultData;
    }

    private String generateComparisonSummary(AirQualityReport reportA, AirQualityReport reportB) {
        int aqiA = reportA.getAqiValue();
        int aqiB = reportB.getAqiValue();

        if (aqiA == 0 || aqiB == 0) {
            return "Données insuffisantes pour la comparaison";
        }

        int difference = Math.abs(aqiA - aqiB);

        if (difference <= 10) {
            return String.format("Les zones %s et %s ont une qualité d'air similaire (différence: %d AQI)",
                    reportA.getZoneName(), reportB.getZoneName(), difference);
        } else if (aqiA < aqiB) {
            return String.format("La zone %s a une meilleure qualité d'air que %s (différence: %d AQI)",
                    reportA.getZoneName(), reportB.getZoneName(), difference);
        } else {
            return String.format("La zone %s a une meilleure qualité d'air que %s (différence: %d AQI)",
                    reportB.getZoneName(), reportA.getZoneName(), difference);
        }
    }

    // Méthode pour injecter des données de test (optionnelle)
    @Transactional
    public void createTestData() {
        log.info("Création de données de test...");

        // Vérifier si des zones existent déjà
        if (zoneRepository.count() == 0) {
            // Créer des zones de test
            Zone paris = Zone.builder()
                    .zoneCode("PAR-CENTRE")
                    .zoneName("Paris Centre")
                    .latitude(new BigDecimal("48.8566"))
                    .longitude(new BigDecimal("2.3522"))
                    .build();

            Zone defense = Zone.builder()
                    .zoneCode("PAR-DEFENSE")
                    .zoneName("La Défense")
                    .latitude(new BigDecimal("48.8925"))
                    .longitude(new BigDecimal("2.2369"))
                    .build();

            zoneRepository.save(paris);
            zoneRepository.save(defense);

            // Créer des mesures AQI
            AQIMeasurement parisAqi = AQIMeasurement.builder()
                    .zone(paris)
                    .aqiValue(45)
                    .healthLevel("Bon")
                    .measurementTime(LocalDateTime.now().minusHours(2))
                    .build();

            AQIMeasurement defenseAqi = AQIMeasurement.builder()
                    .zone(defense)
                    .aqiValue(38)
                    .healthLevel("Bon")
                    .measurementTime(LocalDateTime.now().minusHours(1))
                    .build();

            aqiMeasurementRepository.save(parisAqi);
            aqiMeasurementRepository.save(defenseAqi);

            log.info("Données de test créées avec succès");
        }
    }
}
