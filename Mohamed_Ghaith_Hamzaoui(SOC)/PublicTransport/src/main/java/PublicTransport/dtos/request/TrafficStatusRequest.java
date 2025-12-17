package PublicTransport.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TrafficStatusRequest(
        @NotNull(message = "Status is required") String status,
        @NotBlank(message = "Description is required") String description,
        Integer delayMinutes
) {}
