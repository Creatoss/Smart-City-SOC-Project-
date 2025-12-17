package PublicTransport.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StopRequest(
        @NotBlank(message = "Stop code is required") String code,
        @NotBlank(message = "Stop name is required") String name,
        @NotNull(message = "Latitude is required") Double latitude,
        @NotNull(message = "Longitude is required") Double longitude,
        String address,
        String city
) {}
