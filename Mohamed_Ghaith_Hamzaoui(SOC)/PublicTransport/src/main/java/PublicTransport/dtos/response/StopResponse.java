package PublicTransport.dtos.response;

public record StopResponse(
        Long id,
        String code,
        String name,
        Double latitude,
        Double longitude
) {}
