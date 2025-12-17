package PublicTransport.controllers;

import PublicTransport.dtos.request.LineStopRequest;
import PublicTransport.dtos.response.ConnectionResponse;
import PublicTransport.services.ConnectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/connections")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;

    @PostMapping("/lines/{lineId}")
    public ResponseEntity<Void> addStopToLine(
            @PathVariable Long lineId,
            @Valid @RequestBody LineStopRequest request) {
        connectionService.addStopToLine(lineId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/lines/{lineId}/stops/{stopId}")
    public ResponseEntity<Void> removeStopFromLine(
            @PathVariable Long lineId,
            @PathVariable Integer stopId) {
        connectionService.removeStopFromLine(lineId, stopId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stops/{stopId}")
    public ResponseEntity<ConnectionResponse> getStopConnections(@PathVariable Long stopId) {
        ConnectionResponse response = connectionService.getStopConnections(stopId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stops/code/{stopCode}")
    public ResponseEntity<ConnectionResponse> getStopConnectionsByCode(@PathVariable String stopCode) {
        ConnectionResponse response = connectionService.getStopConnectionsByCode(stopCode);
        return ResponseEntity.ok(response);
    }
}