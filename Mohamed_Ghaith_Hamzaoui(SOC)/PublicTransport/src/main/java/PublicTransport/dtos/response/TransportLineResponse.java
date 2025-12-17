package PublicTransport.dtos.response;

import java.time.LocalDateTime;
import java.util.List;

public record TransportLineResponse(
        Long id,
        String code,
        String name,
        String type,
        String status,
        String operator,
        String color,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<StopResponse> stops
) {}
