package PublicTransport.mappers;

import PublicTransport.dtos.request.ScheduleRequest;
import PublicTransport.dtos.response.ScheduleResponse;
import PublicTransport.entities.Schedule;
import PublicTransport.entities.Stop;
import PublicTransport.entities.TransportLine;
import PublicTransport.enums.ScheduleType;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Component
public class ScheduleMapper {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public Schedule toEntity(ScheduleRequest request, TransportLine line, Stop stop) {
        Schedule schedule = new Schedule();
        schedule.setLine(line);
        schedule.setStop(stop);
        schedule.setDepartureTime(LocalTime.parse(request.departureTime()));
        schedule.setDayOfWeek(DayOfWeek.valueOf(request.dayOfWeek()));

        String scheduleType = request.type() != null ? request.type() : "REGULAR";
        schedule.setType(ScheduleType.valueOf(scheduleType));

        return schedule;
    }

    public ScheduleResponse toResponse(Schedule schedule) {
        return new ScheduleResponse(
                schedule.getId(),
                schedule.getLine().getCode(),
                schedule.getLine().getName(),
                schedule.getStop().getName(),
                schedule.getDepartureTime().format(TIME_FORMATTER),
                schedule.getDayOfWeek().name(),
                schedule.getType().name()
        );
    }
}
