package com.Soc.air_quality_service.repository;

import com.Soc.air_quality_service.domain.PollutantMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PollutantMeasurementRepository extends JpaRepository<PollutantMeasurement, Long> {

    // Version simplifiée
    List<PollutantMeasurement> findByZoneZoneNameAndMeasurementTimeBetween(
            String zoneName,
            LocalDateTime startTime,
            LocalDateTime endTime);

    List<PollutantMeasurement> findByZoneZoneName(String zoneName);

    // Dernières mesures par polluant
    List<PollutantMeasurement> findTop5ByZoneZoneNameOrderByMeasurementTimeDesc(String zoneName);
}
