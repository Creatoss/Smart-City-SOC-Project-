package PublicTransport.mappers;

import PublicTransport.dtos.request.TrafficAlertRequest;
import PublicTransport.dtos.response.TrafficAlertResponse;
import PublicTransport.entities.TrafficAlert;
import PublicTransport.entities.TransportLine;
import PublicTransport.enums.AlertType;
import org.springframework.stereotype.Component;

@Component
public class TrafficAlertMapper {

    public TrafficAlert toEntity(TrafficAlertRequest request, TransportLine line) {
        TrafficAlert alert = new TrafficAlert();
        alert.setType(AlertType.valueOf(request.type()));
        alert.setDescription(request.description());
        alert.setDelayMinutes(request.delayMinutes());
        alert.setExpectedEndTime(request.expectedEndTime());
        alert.setLine(line);
        return alert;
    }

    public TrafficAlertResponse toResponse(TrafficAlert alert) {
        return new TrafficAlertResponse(
                alert.getId(),
                alert.getType().name(),
                alert.getDescription(),
                alert.getDelayMinutes(),
                alert.getStartTime(),
                alert.getExpectedEndTime(),
                alert.getIsActive(),
                alert.getLine() != null ? alert.getLine().getCode() : null,
                alert.getLine() != null ? alert.getLine().getName() : null
        );
    }
}
