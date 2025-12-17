package com.Soc.air_quality_service.domain.soap;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetPollutantRequest", propOrder = {
        "zoneName",
        "dateFrom",
        "dateTo"
})
@XmlRootElement(name = "GetPollutantRequest", namespace = "http://example.com/airquality/ws")
public class GetPollutantRequest {

    @XmlElement(required = true, namespace = "http://example.com/airquality/ws")
    private String zoneName;

    @XmlElement(required = true, namespace = "http://example.com/airquality/ws")
    private String dateFrom;  // Changez de LocalDate à String

    @XmlElement(required = true, namespace = "http://example.com/airquality/ws")
    private String dateTo;    // Changez de LocalDate à String

    // Méthodes utilitaires pour convertir en LocalDate
    public java.time.LocalDate getDateFromAsLocalDate() {
        return java.time.LocalDate.parse(dateFrom);
    }

    public java.time.LocalDate getDateToAsLocalDate() {
        return java.time.LocalDate.parse(dateTo);
    }
}
