package PublicTransport.controllers;

import PublicTransport.dtos.request.StopRequest;
import PublicTransport.dtos.response.StopResponse;
import PublicTransport.services.StopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stops")
@RequiredArgsConstructor
public class StopController {

    private final StopService stopService;

    @PostMapping
    public ResponseEntity<StopResponse> createStop(@Valid @RequestBody StopRequest request) {
        StopResponse response = stopService.createStop(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StopResponse> getStopById(@PathVariable Long id) {
        StopResponse response = stopService.getStopById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<StopResponse> getStopByCode(@PathVariable String code) {
        return stopService.getStopByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<StopResponse>> getAllStops() {
        List<StopResponse> responses = stopService.getAllStops();
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StopResponse> updateStop(
            @PathVariable Long id,
            @Valid @RequestBody StopRequest request) {
        StopResponse response = stopService.updateStop(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStop(@PathVariable Long id) {
        stopService.deleteStop(id);
        return ResponseEntity.noContent().build();
    }
}