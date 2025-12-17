package PublicTransport.services;

import PublicTransport.dtos.request.StopRequest;
import PublicTransport.dtos.response.StopResponse;
import PublicTransport.entities.Stop;
import PublicTransport.mappers.StopMapper;
import PublicTransport.repositories.StopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class StopService {

    private final StopRepository stopRepository;
    private final StopMapper stopMapper;

    public StopResponse createStop(StopRequest request) {
        if (stopRepository.findByCode(request.code()).isPresent()) {
            throw new RuntimeException("Stop code already exists");
        }

        Stop stop = stopMapper.toEntity(request);
        Stop savedStop = stopRepository.save(stop);
        return stopMapper.toResponse(savedStop);
    }

    public StopResponse getStopById(Long id) {
        Stop stop = stopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        return stopMapper.toResponse(stop);
    }

    public Optional<StopResponse> getStopByCode(String code) {
        return stopRepository.findByCode(code)
                .map(stopMapper::toResponse);
    }

    public List<StopResponse> getAllStops() {
        return stopRepository.findAll().stream()
                .map(stopMapper::toResponse)
                .toList();
    }

    public StopResponse updateStop(Long id, StopRequest request) {
        Stop stop = stopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stop not found"));

        stopMapper.updateEntity(stop, request);
        Stop updatedStop = stopRepository.save(stop);
        return stopMapper.toResponse(updatedStop);
    }

    public void deleteStop(Long id) {
        Stop stop = stopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stop not found"));

        if (!stop.getLines().isEmpty()) {
            throw new RuntimeException("Cannot delete stop that is used in transport lines");
        }

        stopRepository.delete(stop);
    }

    public Stop getEntityById(Long id) {
        return stopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stop not found"));
    }
}