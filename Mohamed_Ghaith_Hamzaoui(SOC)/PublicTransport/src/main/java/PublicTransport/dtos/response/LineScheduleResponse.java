package PublicTransport.dtos.response;

import java.util.List;

public record LineScheduleResponse(
        String lineCode,
        String lineName,
        String dayOfWeek,
        List<StopScheduleResponse> schedules
) {
    public record StopScheduleResponse(
            String stopName,
            Integer sequence,
            String departureTime
    ) {}
}
