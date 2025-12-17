package com.Soc.air_quality_service.domain.soap;


import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ComparisonResult", propOrder = {
        "zoneAReport",
        "zoneBReport",
        "comparisonSummary"
})
public class ComparisonResult {

    @XmlElement(required = true)
    private AirQualityReport zoneAReport;

    @XmlElement(required = true)
    private AirQualityReport zoneBReport;

    @XmlElement(required = true)
    private String comparisonSummary;
}