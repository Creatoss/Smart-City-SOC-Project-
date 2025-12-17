package com.Soc.air_quality_service.domain.soap;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CompareZonesRequest", propOrder = {
        "zoneA",
        "zoneB"
})
@XmlRootElement(name = "CompareZonesRequest", namespace = "http://example.com/airquality/ws")
public class CompareZonesRequest {

    @XmlElement(required = true, namespace = "http://example.com/airquality/ws")
    private String zoneA;

    @XmlElement(required = true, namespace = "http://example.com/airquality/ws")
    private String zoneB;
}