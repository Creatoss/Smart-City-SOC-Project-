package com.Soc.air_quality_service.domain.soap;


import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PollutantData", propOrder = {
        "pollutantType",
        "concentrationValue",
        "unit"
})
public class PollutantData {

    @XmlElement(required = true)
    private String pollutantType;

    private float concentrationValue;

    @XmlElement(required = true)
    private String unit;
}
