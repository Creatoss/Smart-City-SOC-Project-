package com.Soc.air_quality_service.domain.soap.endpoint;

import com.Soc.air_quality_service.domain.soap.*;
import com.Soc.air_quality_service.service.AirQualityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
@RequiredArgsConstructor
@Slf4j
public class AirQualityEndpoint {

    private static final String NAMESPACE_URI = "http://example.com/airquality/ws";

    private final AirQualityService airQualityService;

    // Opération 1: GetAirQualityIndexByZone
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetAQIRequest")
    @ResponsePayload
    public GetAQIResponse getAirQualityIndexByZone(@RequestPayload GetAQIRequest request) {
        log.info("SOAP Request: GetAirQualityIndexByZone - Zone: {}", request.getZoneName());

        // Appeler le service métier
        AirQualityReport report = airQualityService.getAirQualityIndexByZone(request.getZoneName());

        // Créer la réponse
        GetAQIResponse response = new GetAQIResponse();
        response.setAirQualityReport(report);

        log.info("SOAP Response: AQI={}, HealthLevel={}",
                report.getAqiValue(), report.getHealthLevel());

        return response;
    }

    // Opération 2: GetPollutantLevels
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetPollutantRequest")
    @ResponsePayload
    public GetPollutantResponse getPollutantLevels(@RequestPayload GetPollutantRequest request) {
        log.info("SOAP Request: GetPollutantLevels - Zone: {}, From: {}, To: {}",
                request.getZoneName(), request.getDateFrom(), request.getDateTo());

        // Appeler le service métier
        var pollutantData = airQualityService.getPollutantLevels(
                request.getZoneName(),
                request.getDateFrom(),
                request.getDateTo());

        // Créer la réponse
        GetPollutantResponse response = new GetPollutantResponse();
        response.setPollutantData(pollutantData);

        log.info("SOAP Response: {} polluants retournés", pollutantData.size());

        return response;
    }

    // Opération 3: CompareZones
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "CompareZonesRequest")
    @ResponsePayload
    public CompareZonesResponse compareZones(@RequestPayload CompareZonesRequest request) {
        log.info("SOAP Request: CompareZones - ZoneA: {}, ZoneB: {}",
                request.getZoneA(), request.getZoneB());

        // Appeler le service métier
        ComparisonResult result = airQualityService.compareZones(
                request.getZoneA(),
                request.getZoneB());

        // Créer la réponse
        CompareZonesResponse response = new CompareZonesResponse();
        response.setComparisonResult(result);

        log.info("SOAP Response: Comparaison terminée - {}", result.getComparisonSummary());

        return response;
    }
}
