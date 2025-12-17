package com.Soc.air_quality_service.domain.soap;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetPollutantResponse", propOrder = {
        "pollutantData"
})
@XmlRootElement(name = "GetPollutantResponse", namespace = "http://example.com/airquality/ws")
public class GetPollutantResponse {

    @XmlElement(name = "pollutantData", namespace = "http://example.com/airquality/ws")
    private List<PollutantData> pollutantData = new ArrayList<>();
}
