package com.Soc.air_quality_service.domain.soap;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AirQualityReport", propOrder = {
        "zoneName",
        "aqiValue",
        "healthLevel",
        "timestamp"
})
public class AirQualityReport {

    @XmlElement(required = true)
    private String zoneName;

    @XmlElement(name = "AQIValue")
    private int aqiValue;

    @XmlElement(required = true)
    private String healthLevel;

    @XmlElement(required = true)
    private LocalDateTime timestamp;
}
