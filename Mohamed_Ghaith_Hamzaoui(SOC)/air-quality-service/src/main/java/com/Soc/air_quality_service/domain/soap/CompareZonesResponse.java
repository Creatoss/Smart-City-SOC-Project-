package com.Soc.air_quality_service.domain.soap;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CompareZonesResponse", propOrder = {
        "comparisonResult"
})
@XmlRootElement(name = "CompareZonesResponse", namespace = "http://example.com/airquality/ws")
public class CompareZonesResponse {

    @XmlElement(required = true, namespace = "http://example.com/airquality/ws")
    private ComparisonResult comparisonResult;
}