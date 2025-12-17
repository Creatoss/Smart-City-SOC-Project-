package com.Soc.air_quality_service.repository;


import com.Soc.air_quality_service.domain.AQIMeasurement;
import com.Soc.air_quality_service.domain.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AQIMeasurementRepository extends JpaRepository<AQIMeasurement, Long> {

    // Trouver la dernière mesure AQI pour une zone
    Optional<AQIMeasurement> findFirstByZoneZoneNameOrderByMeasurementTimeDesc(String zoneName);

    // Trouver les mesures AQI par zone et période
    List<AQIMeasurement> findByZoneZoneNameAndMeasurementTimeBetween(
            String zoneName,
            LocalDateTime startTime,
            LocalDateTime endTime);

    // CORRIGEZ CETTE REQUÊTE : Utilisez CAST au lieu de DATE()
    @Query("SELECT AVG(a.aqiValue) FROM AQIMeasurement a " +
            "WHERE a.zone.zoneName = :zoneName " +
            "AND CAST(a.measurementTime AS date) = CURRENT_DATE")
    Double findTodayAverageAQI(@Param("zoneName") String zoneName);

    // Nouvelle méthode simplifiée (alternative)
    @Query("SELECT a FROM AQIMeasurement a " +
            "WHERE a.zone.zoneName = :zoneName " +
            "AND a.measurementTime >= CURRENT_DATE")
    List<AQIMeasurement> findTodayMeasurements(@Param("zoneName") String zoneName);

    // Trouver toutes les mesures d'une zone
    List<AQIMeasurement> findByZone(Zone zone);
}