package PublicTransport.services;

import PublicTransport.dtos.request.TrafficAlertRequest;
import PublicTransport.dtos.response.TrafficAlertResponse;
import PublicTransport.entities.TrafficAlert;
import PublicTransport.entities.TransportLine;
import PublicTransport.enums.TrafficStatus;
import PublicTransport.mappers.TrafficAlertMapper;
import PublicTransport.repositories.TrafficAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class TrafficAlertManagementService {

    private final TrafficAlertRepository trafficAlertRepository;
    private final TrafficAlertMapper trafficAlertMapper;
    private final TransportLineService transportLineService;

    public TrafficAlertResponse createTrafficAlert(Long lineId, TrafficAlertRequest request) {
        TransportLine line = transportLineService.getEntityById(lineId);

        TrafficAlert alert = trafficAlertMapper.toEntity(request, line);
        alert.setStartTime(LocalDateTime.now());
        TrafficAlert savedAlert = trafficAlertRepository.save(alert);

        if (alert.getDelayMinutes() > 0) {
            line.setStatus(TrafficStatus.DELAYED);
            line.setUpdatedAt(LocalDateTime.now());
        }

        return trafficAlertMapper.toResponse(savedAlert);
    }

    public List<TrafficAlertResponse> getActiveAlerts() {
        return trafficAlertRepository.findByIsActiveTrue().stream()
                .map(trafficAlertMapper::toResponse)
                .toList();
    }

    public List<TrafficAlertResponse> getAlertsByLine(Long lineId) {
        return trafficAlertRepository.findByLineIdAndIsActiveTrue(lineId).stream()
                .map(trafficAlertMapper::toResponse)
                .toList();
    }

    public TrafficAlertResponse deactivateAlert(Long alertId) {
        TrafficAlert alert = trafficAlertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));

        alert.setIsActive(false);
        TrafficAlert updatedAlert = trafficAlertRepository.save(alert);
        return trafficAlertMapper.toResponse(updatedAlert);
    }

    public List<TrafficAlert> getActiveAlertsByLine(Long lineId) {
        return trafficAlertRepository.findByLineIdAndIsActiveTrue(lineId);
    }

    public void deleteAlert(Long alertId) {
        if (!trafficAlertRepository.existsById(alertId)) {
            throw new RuntimeException("Alert not found");
        }
        trafficAlertRepository.deleteById(alertId);
    }
}