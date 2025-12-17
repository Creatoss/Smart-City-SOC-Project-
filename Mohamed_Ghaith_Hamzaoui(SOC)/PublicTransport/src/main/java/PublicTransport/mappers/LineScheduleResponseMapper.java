package PublicTransport.mappers;

import PublicTransport.dtos.response.LineScheduleResponse;
import PublicTransport.entities.Schedule;
import PublicTransport.entities.TransportLine;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class LineScheduleResponseMapper {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public LineScheduleResponse toResponse(TransportLine line, String dayFilter) {
        List<LineScheduleResponse.StopScheduleResponse> schedules = line.getSchedules().stream()
                .filter(schedule -> dayFilter == null ||
                        schedule.getDayOfWeek().name().equals(dayFilter))
                .map(this::toStopSchedule)
                .toList();

        return new LineScheduleResponse(
                line.getCode(),
                line.getName(),
                dayFilter,
                schedules
        );
    }

    private LineScheduleResponse.StopScheduleResponse toStopSchedule(Schedule schedule) {
        Integer sequence = schedule.getLine().getStops().stream()
                .filter(ls -> ls.getStop().getId().equals(schedule.getStop().getId()))
                .findFirst()
                .map(ls -> ls.getSequence())
                .orElse(null);

        return new LineScheduleResponse.StopScheduleResponse(
                schedule.getStop().getName(),
                sequence,
                schedule.getDepartureTime().format(TIME_FORMATTER)
        );
    }
}