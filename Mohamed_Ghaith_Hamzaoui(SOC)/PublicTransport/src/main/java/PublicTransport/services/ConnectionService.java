package PublicTransport.services;

import PublicTransport.dtos.request.LineStopRequest;
import PublicTransport.dtos.response.ConnectionResponse;
import PublicTransport.entities.LineStop;
import PublicTransport.entities.Stop;
import PublicTransport.entities.TransportLine;
import PublicTransport.mappers.ConnectionResponseMapper;
import PublicTransport.mappers.LineStopMapper;
import PublicTransport.repositories.LineStopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ConnectionService {

    private final LineStopRepository lineStopRepository;
    private final LineStopMapper lineStopMapper;
    private final ConnectionResponseMapper connectionResponseMapper;
    private final TransportLineService transportLineService;
    private final StopService stopService;

    public void addStopToLine(Long lineId, LineStopRequest request) {
        TransportLine line = transportLineService.getEntityById(lineId);
        Stop stop = stopService.getEntityById(request.stopId());

        boolean stopAlreadyInLine = line.getStops().stream()
                .anyMatch(ls -> ls.getStop().getId().equals(stop.getId()));

        if (stopAlreadyInLine) {
            throw new RuntimeException("Stop is already in line");
        }

        LineStop lineStop = lineStopMapper.toEntity(request, line, stop);
        lineStopRepository.save(lineStop);
    }

    public void removeStopFromLine(Long lineId, Integer stopId) {
        TransportLine line = transportLineService.getEntityById(lineId);

        LineStop lineStopToRemove = line.getStops().stream()
                .filter(ls -> ls.getStop().getId().equals(stopId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Stop is not in line"));

        lineStopRepository.delete(lineStopToRemove);
    }

    public ConnectionResponse getStopConnections(Long stopId) {
        Stop stop = stopService.getEntityById(stopId);
        List<LineStop> connections = lineStopRepository.findByStopId(stopId);
        return connectionResponseMapper.toResponse(stop, connections);
    }

    public ConnectionResponse getStopConnectionsByCode(String stopCode) {
        var stop = stopService.getStopByCode(stopCode)
                .orElseThrow(() -> new RuntimeException("Stop not found"));

        Stop stopEntity = stopService.getEntityById(stop.id());
        List<LineStop> connections = lineStopRepository.findByStopId(stop.id());
        return connectionResponseMapper.toResponse(stopEntity, connections);
    }
}