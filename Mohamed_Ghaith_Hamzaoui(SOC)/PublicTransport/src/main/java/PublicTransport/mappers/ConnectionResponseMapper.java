package PublicTransport.mappers;

import PublicTransport.dtos.response.ConnectionResponse;
import PublicTransport.entities.LineStop;
import PublicTransport.entities.Stop;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ConnectionResponseMapper {

    public ConnectionResponse toResponse(Stop stop, List<LineStop> connections) {
        List<ConnectionResponse.LineConnection> lineConnections = connections.stream()
                .map(this::toLineConnection)
                .toList();

        return new ConnectionResponse(
                stop.getName(),
                lineConnections
        );
    }

    private ConnectionResponse.LineConnection toLineConnection(LineStop lineStop) {
        return new ConnectionResponse.LineConnection(
                lineStop.getLine().getCode(),
                lineStop.getLine().getName(),
                lineStop.getLine().getType().name(),
                getDirection(lineStop),
                10 // Default wait time
        );
    }

    private String getDirection(LineStop lineStop) {
        List<LineStop> stops = lineStop.getLine().getStops();
        if (stops.size() < 2) return "Unknown";

        int totalStops = stops.size();
        int currentSequence = lineStop.getSequence();

        return currentSequence <= totalStops / 2 ? "Outbound" : "Inbound";
    }
}