package com.Soc.air_quality_service.repository;

import com.Soc.air_quality_service.domain.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Long> {

    // Trouver une zone par son code
    Optional<Zone> findByZoneCode(String zoneCode);

    // Trouver une zone par son nom
    Optional<Zone> findByZoneName(String zoneName);

    // Vérifier si une zone existe par son code
    boolean existsByZoneCode(String zoneCode);
}