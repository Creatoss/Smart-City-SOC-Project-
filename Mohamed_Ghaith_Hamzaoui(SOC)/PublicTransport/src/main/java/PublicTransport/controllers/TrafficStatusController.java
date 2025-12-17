package PublicTransport.controllers;

import PublicTransport.dtos.request.TrafficStatusRequest;
import PublicTransport.dtos.response.TrafficStatusResponse;
import PublicTransport.services.TrafficStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/status")
@RequiredArgsConstructor
public class TrafficStatusController {

    private final TrafficStatusService trafficStatusService;

    @GetMapping("/lines/{lineId}")
    public ResponseEntity<TrafficStatusResponse> getTrafficStatus(@PathVariable Long lineId) {
        TrafficStatusResponse response = trafficStatusService.getTrafficStatus(lineId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/lines/code/{lineCode}")
    public ResponseEntity<TrafficStatusResponse> getTrafficStatusByCode(@PathVariable String lineCode) {
        TrafficStatusResponse response = trafficStatusService.getTrafficStatusByCode(lineCode);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/lines/{lineId}")
    public ResponseEntity<TrafficStatusResponse> updateTrafficStatus(
            @PathVariable Long lineId,
            @Valid @RequestBody TrafficStatusRequest request) {
        TrafficStatusResponse response = trafficStatusService.updateTrafficStatus(lineId, request);
        return ResponseEntity.ok(response);
    }
}