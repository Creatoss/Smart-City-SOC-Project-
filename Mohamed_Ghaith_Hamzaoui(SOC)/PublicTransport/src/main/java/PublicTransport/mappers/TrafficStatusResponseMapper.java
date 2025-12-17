package PublicTransport.mappers;

import PublicTransport.dtos.response.TrafficAlertResponse;
import PublicTransport.dtos.response.TrafficStatusResponse;
import PublicTransport.entities.TrafficAlert;
import PublicTransport.entities.TransportLine;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TrafficStatusResponseMapper {

    private final TrafficAlertMapper trafficAlertMapper;

    public TrafficStatusResponseMapper(TrafficAlertMapper trafficAlertMapper) {
        this.trafficAlertMapper = trafficAlertMapper;
    }

    public TrafficStatusResponse toResponse(TransportLine line, List<TrafficAlert> alerts) {
        List<TrafficAlertResponse> alertResponses = alerts.stream()
                .map(trafficAlertMapper::toResponse)
                .toList();

        Integer maxDelay = alerts.stream()
                .filter(TrafficAlert::getIsActive)
                .mapToInt(TrafficAlert::getDelayMinutes)
                .max()
                .orElse(0);

        return new TrafficStatusResponse(
                line.getCode(),
                line.getName(),
                line.getStatus().name(),
                "Current status",
                maxDelay,
                line.getUpdatedAt() != null ? line.getUpdatedAt() : line.getCreatedAt(),
                alertResponses
        );
    }
}
