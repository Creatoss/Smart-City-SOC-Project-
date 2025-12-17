package PublicTransport.dtos.request;

import jakarta.validation.constraints.NotNull;

public record LineStopRequest(
        @NotNull(message = "Stop ID is required") Long stopId,
        @NotNull(message = "Sequence number is required") Integer sequence,
        Integer travelTimeToNext
) {}
