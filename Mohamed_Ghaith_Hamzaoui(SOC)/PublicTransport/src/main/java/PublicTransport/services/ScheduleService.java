package PublicTransport.services;

import PublicTransport.dtos.request.ScheduleRequest;
import PublicTransport.dtos.response.LineScheduleResponse;
import PublicTransport.dtos.response.ScheduleResponse;
import PublicTransport.entities.Schedule;
import PublicTransport.entities.Stop;
import PublicTransport.entities.TransportLine;
import PublicTransport.mappers.LineScheduleResponseMapper;
import PublicTransport.mappers.ScheduleMapper;
import PublicTransport.repositories.ScheduleRepository;
import PublicTransport.services.StopService;
import PublicTransport.services.TransportLineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final ScheduleMapper scheduleMapper;
    private final LineScheduleResponseMapper lineScheduleResponseMapper;
    private final TransportLineService transportLineService;
    private final StopService stopService;

    public ScheduleResponse createSchedule(Long lineId, ScheduleRequest request) {
        TransportLine line = transportLineService.getEntityById(lineId);
        Stop stop = stopService.getEntityById(request.stopId());

        boolean stopBelongsToLine = line.getStops().stream()
                .anyMatch(ls -> ls.getStop().getId().equals(stop.getId()));

        if (!stopBelongsToLine) {
            throw new RuntimeException("Stop does not belong to line");
        }

        Schedule schedule = scheduleMapper.toEntity(request, line, stop);
        Schedule savedSchedule = scheduleRepository.save(schedule);
        return scheduleMapper.toResponse(savedSchedule);
    }

    public LineScheduleResponse getLineSchedules(Long lineId, String dayOfWeek) {
        TransportLine line = transportLineService.getEntityById(lineId);
        return lineScheduleResponseMapper.toResponse(line, dayOfWeek);
    }

    public List<ScheduleResponse> getSchedulesByStop(Long stopId) {
        Stop stop = stopService.getEntityById(stopId);
        return stop.getSchedules().stream()
                .map(scheduleMapper::toResponse)
                .toList();
    }

    public List<ScheduleResponse> getAllSchedules() {
        return scheduleRepository.findAll().stream()
                .map(scheduleMapper::toResponse)
                .toList();
    }

    public void deleteSchedule(Long scheduleId) {
        if (!scheduleRepository.existsById(scheduleId)) {
            throw new RuntimeException("Schedule not found");
        }
        scheduleRepository.deleteById(scheduleId);
    }
}