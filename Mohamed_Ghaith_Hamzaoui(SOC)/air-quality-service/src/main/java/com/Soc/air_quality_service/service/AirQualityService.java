package com.Soc.air_quality_service.service;

import com.Soc.air_quality_service.domain.soap.AirQualityReport;
import com.Soc.air_quality_service.domain.soap.ComparisonResult;
import com.Soc.air_quality_service.domain.soap.PollutantData;

import java.time.LocalDate;
import java.util.List;

public interface AirQualityService {

    // Opération 1: Obtenir l'indice AQI pour une zone
    AirQualityReport getAirQualityIndexByZone(String zoneName);

    // Opération 2: Obtenir les niveaux de polluants
    List<PollutantData> getPollutantLevels(String zoneName, String dateFrom, String dateTo);

    // Opération 3: Comparer deux zones
    ComparisonResult compareZones(String zoneA, String zoneB);
}