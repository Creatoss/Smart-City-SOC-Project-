package PublicTransport.mappers;


import PublicTransport.dtos.request.StopRequest;
import PublicTransport.dtos.response.StopResponse;
import PublicTransport.entities.Location;
import PublicTransport.entities.Stop;
import org.springframework.stereotype.Component;

@Component
public class StopMapper {

    public Stop toEntity(StopRequest request) {
        Stop stop = new Stop();
        stop.setCode(request.code());
        stop.setName(request.name());

        Location location = new Location();
        location.setLatitude(request.latitude());
        location.setLongitude(request.longitude());
        stop.setLocation(location);

        return stop;
    }

    public StopResponse toResponse(Stop stop) {
        return new StopResponse(
                stop.getId(),
                stop.getCode(),
                stop.getName(),
                stop.getLocation() != null ? stop.getLocation().getLatitude() : null,
                stop.getLocation() != null ? stop.getLocation().getLongitude() : null

        );
    }

    public void updateEntity(Stop stop, StopRequest request) {
        if (request.name() != null) stop.setName(request.name());


        if (request.latitude() != null || request.longitude() != null) {
            Location location = stop.getLocation() != null ? stop.getLocation() : new Location();
            if (request.latitude() != null) location.setLatitude(request.latitude());
            if (request.longitude() != null) location.setLongitude(request.longitude());
            stop.setLocation(location);
        }
    }
}