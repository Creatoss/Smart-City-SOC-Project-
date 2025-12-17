package PublicTransport.dtos.response;

import java.time.LocalDateTime;

public record TrafficAlertResponse(
        Long id,
        String type,
        String description,
        Integer delayMinutes,
        LocalDateTime startTime,
        LocalDateTime expectedEndTime,
        Boolean isActive,
        String lineCode,
        String lineName
) {}
