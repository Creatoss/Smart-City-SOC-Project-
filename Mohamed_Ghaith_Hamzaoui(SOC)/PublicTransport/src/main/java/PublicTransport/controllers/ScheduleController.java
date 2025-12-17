package PublicTransport.controllers;

import PublicTransport.dtos.request.ScheduleRequest;
import PublicTransport.dtos.response.LineScheduleResponse;
import PublicTransport.dtos.response.ScheduleResponse;
import PublicTransport.services.ScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @PostMapping("/lines/{lineId}")
    public ResponseEntity<ScheduleResponse> createSchedule(
            @PathVariable Long lineId,
            @Valid @RequestBody ScheduleRequest request) {
        ScheduleResponse response = scheduleService.createSchedule(lineId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/lines/{lineId}")
    public ResponseEntity<LineScheduleResponse> getLineSchedules(
            @PathVariable Long lineId,
            @RequestParam(required = false) String dayOfWeek) {
        LineScheduleResponse response = scheduleService.getLineSchedules(lineId, dayOfWeek);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stops/{stopId}")
    public ResponseEntity<List<ScheduleResponse>> getSchedulesByStop(@PathVariable Long stopId) {
        List<ScheduleResponse> responses = scheduleService.getSchedulesByStop(stopId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping
    public ResponseEntity<List<ScheduleResponse>> getAllSchedules() {
        List<ScheduleResponse> responses = scheduleService.getAllSchedules();
        return ResponseEntity.ok(responses);
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long scheduleId) {
        scheduleService.deleteSchedule(scheduleId);
        return ResponseEntity.noContent().build();
    }
}