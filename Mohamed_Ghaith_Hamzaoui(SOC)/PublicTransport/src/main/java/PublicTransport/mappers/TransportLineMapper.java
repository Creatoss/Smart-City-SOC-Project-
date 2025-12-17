package PublicTransport.mappers;

import PublicTransport.dtos.request.TransportLineRequest;
import PublicTransport.dtos.response.TransportLineResponse;
import PublicTransport.entities.TransportLine;
import PublicTransport.enums.TrafficStatus;
import PublicTransport.enums.TransportType;
import org.springframework.stereotype.Component;

@Component
public class TransportLineMapper {

    public TransportLine toEntity(TransportLineRequest request) {
        TransportLine line = new TransportLine();
        line.setCode(request.code());
        line.setName(request.name());
        line.setType(TransportType.valueOf(request.type()));
        line.setOperator(request.operator());
        line.setColor(request.color());
        return line;
    }

    public TransportLineResponse toResponse(TransportLine line) {
        return new TransportLineResponse(
                line.getId(),
                line.getCode(),
                line.getName(),
                line.getType().name(),
                line.getStatus().name(),
                line.getOperator(),
                line.getColor(),
                line.getCreatedAt(),
                line.getUpdatedAt(),
                null // Stops will be set separately if needed
        );
    }

    public void updateEntity(TransportLine line, TransportLineRequest request) {
        if (request.name() != null) line.setName(request.name());
        if (request.type() != null) line.setType(TransportType.valueOf(request.type()));
        if (request.operator() != null) line.setOperator(request.operator());
        if (request.color() != null) line.setColor(request.color());
    }

    public void updateStatus(TransportLine line, String status) {
        line.setStatus(TrafficStatus.valueOf(status));
    }
}