package PublicTransport.dtos.response;

import java.util.List;

public record ConnectionResponse(
        String stopName,
        List<LineConnection> connections
) {
    public record LineConnection(
            String lineCode,
            String lineName,
            String type,
            String direction,
            Integer waitTime
    ) {}
}
