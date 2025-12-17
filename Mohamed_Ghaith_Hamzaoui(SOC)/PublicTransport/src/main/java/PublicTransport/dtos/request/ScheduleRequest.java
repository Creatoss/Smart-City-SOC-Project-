package PublicTransport.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ScheduleRequest(
        @NotNull(message = "Stop ID is required") Long stopId,
        @NotBlank(message = "Departure time is required") String departureTime,
        @NotBlank(message = "Day of week is required") String dayOfWeek,
        String type
) {}
