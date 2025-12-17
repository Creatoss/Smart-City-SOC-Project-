package PublicTransport.services;

import PublicTransport.dtos.request.TrafficStatusRequest;
import PublicTransport.dtos.response.TrafficStatusResponse;
import PublicTransport.entities.TransportLine;
import PublicTransport.enums.TrafficStatus;
import PublicTransport.mappers.TrafficStatusResponseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class TrafficStatusService {

    private final TransportLineService transportLineService;
    private final PublicTransport.services.TrafficAlertManagementService trafficAlertManagementService;
    private final TrafficStatusResponseMapper trafficStatusResponseMapper;

    public TrafficStatusResponse getTrafficStatus(Long lineId) {
        TransportLine line = transportLineService.getEntityById(lineId);
        var alerts = trafficAlertManagementService.getActiveAlertsByLine(lineId);
        return trafficStatusResponseMapper.toResponse(line, alerts);
    }

    public TrafficStatusResponse updateTrafficStatus(Long lineId, TrafficStatusRequest request) {
        TransportLine line = transportLineService.getEntityById(lineId);

        line.setStatus(TrafficStatus.valueOf(request.status()));
        line.setUpdatedAt(LocalDateTime.now());

        var alerts = trafficAlertManagementService.getActiveAlertsByLine(lineId);
        return trafficStatusResponseMapper.toResponse(line, alerts);
    }

    public TrafficStatusResponse getTrafficStatusByCode(String lineCode) {
        TransportLine line = transportLineService.getEntityByCode(lineCode);
        var alerts = trafficAlertManagementService.getActiveAlertsByLine(line.getId());
        return trafficStatusResponseMapper.toResponse(line, alerts);
    }
}