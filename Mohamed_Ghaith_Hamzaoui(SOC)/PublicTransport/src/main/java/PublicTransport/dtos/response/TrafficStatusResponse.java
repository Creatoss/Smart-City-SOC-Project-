package PublicTransport.dtos.response;

import java.time.LocalDateTime;
import java.util.List;

public record TrafficStatusResponse(
        String lineCode,
        String lineName,
        String status,
        String description,
        Integer delayMinutes,
        LocalDateTime lastUpdated,
        List<TrafficAlertResponse> activeAlerts
) {}
