package PublicTransport.services;

import PublicTransport.dtos.request.TransportLineRequest;
import PublicTransport.dtos.response.TransportLineResponse;
import PublicTransport.entities.TransportLine;
import PublicTransport.enums.TransportType;
import PublicTransport.mappers.TransportLineMapper;
import PublicTransport.repositories.TransportLineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class TransportLineService {

    private final TransportLineRepository transportLineRepository;
    private final TransportLineMapper transportLineMapper;

    public TransportLineResponse createTransportLine(TransportLineRequest request) {
        if (transportLineRepository.findByCode(request.code()).isPresent()) {
            throw new RuntimeException("Line code already exists");
        }

        TransportLine line = transportLineMapper.toEntity(request);
        line.setCreatedAt(LocalDateTime.now());
        TransportLine savedLine = transportLineRepository.save(line);
        return transportLineMapper.toResponse(savedLine);
    }

    public TransportLineResponse getTransportLineById(Long id) {
        TransportLine line = transportLineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transport line not found"));
        return transportLineMapper.toResponse(line);
    }

    public Optional<TransportLineResponse> getTransportLineByCode(String code) {
        return transportLineRepository.findByCode(code)
                .map(transportLineMapper::toResponse);
    }

    public List<TransportLineResponse> getAllTransportLines() {
        return transportLineRepository.findAll().stream()
                .map(transportLineMapper::toResponse)
                .toList();
    }

    public TransportLineResponse updateTransportLine(Long id, TransportLineRequest request) {
        TransportLine line = transportLineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transport line not found"));

        transportLineMapper.updateEntity(line, request);
        line.setUpdatedAt(LocalDateTime.now());
        TransportLine updatedLine = transportLineRepository.save(line);
        return transportLineMapper.toResponse(updatedLine);
    }

    public void deleteTransportLine(Long id) {
        if (!transportLineRepository.existsById(id)) {
            throw new RuntimeException("Transport line not found");
        }
        transportLineRepository.deleteById(id);
    }

    public TransportLine getEntityById(Long id) {
        return transportLineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transport line not found"));
    }

    public TransportLine getEntityByCode(String code) {
        return transportLineRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Transport line not found"));
    }
}