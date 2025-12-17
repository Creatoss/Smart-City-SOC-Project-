package PublicTransport.dtos.response;

public record ScheduleResponse(
        Long id,
        String lineCode,
        String lineName,
        String stopName,
        String departureTime,
        String dayOfWeek,
        String scheduleType
) {}
