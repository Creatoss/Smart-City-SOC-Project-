package PublicTransport.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record TrafficAlertRequest(
        @NotNull(message = "Alert type is required") String type,
        @NotBlank(message = "Description is required") String description,
        @NotNull(message = "Delay minutes is required") Integer delayMinutes,
        LocalDateTime expectedEndTime
) {}