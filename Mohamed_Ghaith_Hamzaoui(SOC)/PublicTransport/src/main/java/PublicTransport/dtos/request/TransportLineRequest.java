package PublicTransport.dtos.request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TransportLineRequest(
        @NotBlank(message = "Line code is required") String code,
        @NotBlank(message = "Line name is required") String name,
        @NotNull(message = "Transport type is required") String type,
        String operator,
        String color
) {}