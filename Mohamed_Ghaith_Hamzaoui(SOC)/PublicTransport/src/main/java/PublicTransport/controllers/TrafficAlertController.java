package PublicTransport.controllers;

import PublicTransport.dtos.request.TrafficAlertRequest;
import PublicTransport.dtos.response.TrafficAlertResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class TrafficAlertController {

    private final PublicTransport.services.TrafficAlertManagementService trafficAlertManagementService;

    @PostMapping("/lines/{lineId}")
    public ResponseEntity<TrafficAlertResponse> createTrafficAlert(
            @PathVariable Long lineId,
            @Valid @RequestBody TrafficAlertRequest request) {
        TrafficAlertResponse response = trafficAlertManagementService.createTrafficAlert(lineId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TrafficAlertResponse>> getActiveAlerts() {
        List<TrafficAlertResponse> responses = trafficAlertManagementService.getActiveAlerts();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/lines/{lineId}")
    public ResponseEntity<List<TrafficAlertResponse>> getAlertsByLine(@PathVariable Long lineId) {
        List<TrafficAlertResponse> responses = trafficAlertManagementService.getAlertsByLine(lineId);
        return ResponseEntity.ok(responses);
    }

    @PatchMapping("/{alertId}/deactivate")
    public ResponseEntity<TrafficAlertResponse> deactivateAlert(@PathVariable Long alertId) {
        TrafficAlertResponse response = trafficAlertManagementService.deactivateAlert(alertId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{alertId}")
    public ResponseEntity<Void> deleteAlert(@PathVariable Long alertId) {
        trafficAlertManagementService.deleteAlert(alertId);
        return ResponseEntity.noContent().build();
    }
}