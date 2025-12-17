package PublicTransport.controllers;

import PublicTransport.dtos.request.TransportLineRequest;
import PublicTransport.dtos.response.TransportLineResponse;
import PublicTransport.services.TransportLineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lines")
@RequiredArgsConstructor
public class TransportLineController {

    private final TransportLineService transportLineService;

    @PostMapping
    public ResponseEntity<TransportLineResponse> createTransportLine(@Valid @RequestBody TransportLineRequest request) {
        TransportLineResponse response = transportLineService.createTransportLine(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransportLineResponse> getTransportLineById(@PathVariable Long id) {
        TransportLineResponse response = transportLineService.getTransportLineById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<TransportLineResponse> getTransportLineByCode(@PathVariable String code) {
        return transportLineService.getTransportLineByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<TransportLineResponse>> getAllTransportLines() {
        List<TransportLineResponse> responses = transportLineService.getAllTransportLines();
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransportLineResponse> updateTransportLine(
            @PathVariable Long id,
            @Valid @RequestBody TransportLineRequest request) {
        TransportLineResponse response = transportLineService.updateTransportLine(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransportLine(@PathVariable Long id) {
        transportLineService.deleteTransportLine(id);
        return ResponseEntity.noContent().build();
    }
}