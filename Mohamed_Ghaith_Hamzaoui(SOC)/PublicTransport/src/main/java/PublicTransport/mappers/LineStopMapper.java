package PublicTransport.mappers;


import PublicTransport.dtos.request.LineStopRequest;
import PublicTransport.entities.LineStop;
import PublicTransport.entities.Stop;
import PublicTransport.entities.TransportLine;
import org.springframework.stereotype.Component;

@Component
public class LineStopMapper {

    public LineStop toEntity(LineStopRequest request, TransportLine line, Stop stop) {
        LineStop lineStop = new LineStop();
        lineStop.setLine(line);
        lineStop.setStop(stop);
        lineStop.setSequence(request.sequence());
        lineStop.setTravelTimeToNext(request.travelTimeToNext());
        return lineStop;
    }
}