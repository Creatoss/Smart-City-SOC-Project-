package PublicTransport.configurations ;

import PublicTransport.entities.*;
import PublicTransport.enums.*;
import PublicTransport.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
//@Profile("dev") // Only run in development profile
@Transactional
public class DatabaseSeeder implements CommandLineRunner {

    private final TransportLineRepository transportLineRepository;
    private final StopRepository stopRepository;
    private final LineStopRepository lineStopRepository;
    private final ScheduleRepository scheduleRepository;
    private final TrafficAlertRepository trafficAlertRepository;

    @Override
    public void run(String... args) {
        if (transportLineRepository.count() == 0) {
            System.out.println("Seeding database with Tunisian transport data...");
            seedStops();
            seedTransportLines();
            seedLineStops();
            seedSchedules();
            seedTrafficAlerts();
            System.out.println("Database seeded successfully!");
        } else {
            System.out.println("Database already contains data. Skipping seeding.");
        }
    }

    private void seedStops() {
        System.out.println("Seeding stops...");

        // Tunis Metro Stops
        Stop tunisMarine = createStop("METRO-TUN-001", "Tunis Marine", 36.7993, 10.1766);
        Stop habibThameur = createStop("METRO-TUN-002", "Habib Thameur", 36.7944, 10.1794);
        Stop republique = createStop("METRO-TUN-003", "République", 36.7908, 10.1814);
        Stop babElKhadhra = createStop("METRO-TUN-004", "Bab El Khadhra", 36.8044, 10.1642);
        Stop bardo = createStop("METRO-TUN-005", "Le Bardo", 36.8092, 10.1375);

        // Tunis Bus Stops
        Stop ariana = createStop("BUS-TUN-001", "Ariana", 36.8625, 10.1956);
        Stop menzah = createStop("BUS-TUN-002", "Menzah", 36.8392, 10.1589);
        Stop lac = createStop("BUS-TUN-003", "Lac", 36.8389, 10.2433);
        Stop marsa = createStop("BUS-TUN-004", "La Marsa", 36.8769, 10.3253);
        Stop carthage = createStop("BUS-TUN-005", "Carthage", 36.8547, 10.3325);
        Stop sidiBouSaid = createStop("BUS-TUN-006", "Sidi Bou Said", 36.8697, 10.3414);

        // Train Stations
        Stop tunisVille = createStop("TRAIN-TUN-001", "Tunis Ville", 36.8008, 10.1808);
        Stop arianaGare = createStop("TRAIN-TUN-002", "Ariana Gare", 36.8639, 10.1964);
        Stop marsaPlage = createStop("TRAIN-TUN-003", "Marsa Plage", 36.8822, 10.3211);
        Stop rades = createStop("TRAIN-TUN-004", "Radès", 36.7686, 10.2761);
        Stop benArous = createStop("TRAIN-TUN-005", "Ben Arous", 36.7469, 10.2358);

        // Regional Bus Stops
        Stop sousse = createStop("BUS-REG-001", "Sousse", 35.8254, 10.6370);
        Stop monastir = createStop("BUS-REG-002", "Monastir", 35.7780, 10.8262);
        Stop sfax = createStop("BUS-REG-003", "Sfax", 34.7406, 10.7603);
        Stop kairouan = createStop("BUS-REG-004", "Kairouan", 35.6719, 10.1005);
        Stop hammamet = createStop("BUS-REG-005", "Hammamet", 36.4000, 10.6167);

        stopRepository.saveAll(Arrays.asList(
                tunisMarine, habibThameur, republique, babElKhadhra, bardo,
                ariana, menzah, lac, marsa, carthage, sidiBouSaid,
                tunisVille, arianaGare, marsaPlage, rades, benArous,
                sousse, monastir, sfax, kairouan, hammamet
        ));
    }

    private Stop createStop(String code, String name, double lat, double lon) {
        Stop stop = new Stop();
        stop.setCode(code);
        stop.setName(name);

        Location location = new Location();
        location.setLatitude(lat);
        location.setLongitude(lon);
        stop.setLocation(location);

        return stop;
    }

    private void seedTransportLines() {
        System.out.println("Seeding transport lines...");

        // Metro Lines
        TransportLine metroLigne4 = createLine("METRO-4", "Métro Ligne 4", TransportType.METRO, "Transtu", "#005CA9");
        TransportLine metroLigne5 = createLine("METRO-5", "Métro Ligne 5", TransportType.METRO, "Transtu", "#FF6600");

        // Bus Lines
        TransportLine bus28 = createLine("BUS-28", "Bus 28 - Tunis Centre", TransportType.BUS, "Transtu", "#8B4513");
        TransportLine bus35 = createLine("BUS-35", "Bus 35 - Banlieue Nord", TransportType.BUS, "Transtu", "#228B22");
        TransportLine bus50 = createLine("BUS-50", "Bus 50 - Côtière", TransportType.BUS, "Transtu", "#DC143C");

        // Train Lines
        TransportLine trainTGM = createLine("TGM-1", "TGM Tunis - La Marsa", TransportType.TRAIN, "SNCFT", "#FFD700");
        TransportLine trainBanlieue = createLine("TRAIN-2", "Train Banlieue Sud", TransportType.TRAIN, "SNCFT", "#9370DB");

        // Regional Bus Lines
        TransportLine busSousse = createLine("BUS-S-101", "Tunis - Sousse", TransportType.BUS, "SNTRI", "#2E8B57");
        TransportLine busMonastir = createLine("BUS-M-102", "Tunis - Monastir", TransportType.BUS, "SNTRI", "#FF8C00");

        transportLineRepository.saveAll(Arrays.asList(
                metroLigne4, metroLigne5,
                bus28, bus35, bus50,
                trainTGM, trainBanlieue,
                busSousse, busMonastir
        ));
    }

    private TransportLine createLine(String code, String name, TransportType type, String operator, String color) {
        TransportLine line = new TransportLine();
        line.setCode(code);
        line.setName(name);
        line.setType(type);
        line.setOperator(operator);
        line.setColor(color);
        line.setCreatedAt(LocalDateTime.now());
        line.setStatus(TrafficStatus.NORMAL);
        return line;
    }

    private void seedLineStops() {
        System.out.println("Seeding line stops connections...");

        // Get lines
        TransportLine metroLigne4 = transportLineRepository.findByCode("METRO-4")
                .orElseThrow(() -> new RuntimeException("Line METRO-4 not found"));
        TransportLine bus28 = transportLineRepository.findByCode("BUS-28")
                .orElseThrow(() -> new RuntimeException("Line BUS-28 not found"));
        TransportLine trainTGM = transportLineRepository.findByCode("TGM-1")
                .orElseThrow(() -> new RuntimeException("Line TGM-1 not found"));
        TransportLine busSousse = transportLineRepository.findByCode("BUS-S-101")
                .orElseThrow(() -> new RuntimeException("Line BUS-S-101 not found"));

        // Get stops
        Stop tunisMarine = stopRepository.findByCode("METRO-TUN-001")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop habibThameur = stopRepository.findByCode("METRO-TUN-002")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop republique = stopRepository.findByCode("METRO-TUN-003")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop ariana = stopRepository.findByCode("BUS-TUN-001")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop menzah = stopRepository.findByCode("BUS-TUN-002")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop tunisVille = stopRepository.findByCode("TRAIN-TUN-001")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop marsa = stopRepository.findByCode("BUS-TUN-004")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop sousse = stopRepository.findByCode("BUS-REG-001")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop hammamet = stopRepository.findByCode("BUS-REG-005")
                .orElseThrow(() -> new RuntimeException("Stop not found"));

        // Metro Ligne 4 stops
        createLineStop(metroLigne4, tunisMarine, 1, 0);
        createLineStop(metroLigne4, habibThameur, 2, 3);
        createLineStop(metroLigne4, republique, 3, 2);

        // Bus 28 stops
        createLineStop(bus28, ariana, 1, 5);
        createLineStop(bus28, menzah, 2, 7);
        createLineStop(bus28, tunisVille, 3, 10);

        // TGM Train stops
        createLineStop(trainTGM, tunisVille, 1, 0);
        createLineStop(trainTGM, marsa, 2, 25);

        // Regional bus Tunis-Sousse
        createLineStop(busSousse, tunisVille, 1, 0);
        createLineStop(busSousse, hammamet, 2, 60);
        createLineStop(busSousse, sousse, 3, 120);

        System.out.println("Line stops connections created!");
    }

    private void createLineStop(TransportLine line, Stop stop, int sequence, int travelTime) {
        LineStop lineStop = new LineStop();
        lineStop.setLine(line);
        lineStop.setStop(stop);
        lineStop.setSequence(sequence);
        lineStop.setTravelTimeToNext(travelTime);
        lineStopRepository.save(lineStop);
    }

    private void seedSchedules() {
        System.out.println("Seeding schedules...");

        // Get lines and stops
        TransportLine metroLigne4 = transportLineRepository.findByCode("METRO-4")
                .orElseThrow(() -> new RuntimeException("Line METRO-4 not found"));
        TransportLine bus28 = transportLineRepository.findByCode("BUS-28")
                .orElseThrow(() -> new RuntimeException("Line BUS-28 not found"));
        TransportLine trainTGM = transportLineRepository.findByCode("TGM-1")
                .orElseThrow(() -> new RuntimeException("Line TGM-1 not found"));

        Stop tunisMarine = stopRepository.findByCode("METRO-TUN-001")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop habibThameur = stopRepository.findByCode("METRO-TUN-002")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop ariana = stopRepository.findByCode("BUS-TUN-001")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop tunisVille = stopRepository.findByCode("TRAIN-TUN-001")
                .orElseThrow(() -> new RuntimeException("Stop not found"));
        Stop marsa = stopRepository.findByCode("BUS-TUN-004")
                .orElseThrow(() -> new RuntimeException("Stop not found"));

        // Metro schedules (every 10 minutes)
        for (int hour = 6; hour <= 22; hour++) {
            for (int minute = 0; minute < 60; minute += 10) {
                createSchedule(metroLigne4, tunisMarine, hour, minute, DayOfWeek.MONDAY, ScheduleType.REGULAR);
                createSchedule(metroLigne4, habibThameur, hour, minute + 3, DayOfWeek.MONDAY, ScheduleType.REGULAR);
            }
        }

        // Bus schedules (every 15 minutes during peak hours)
        for (int hour = 7; hour <= 9; hour++) {
            for (int minute = 0; minute < 60; minute += 15) {
                createSchedule(bus28, ariana, hour, minute, DayOfWeek.MONDAY, ScheduleType.REGULAR);
            }
        }
        for (int hour = 16; hour <= 19; hour++) {
            for (int minute = 0; minute < 60; minute += 15) {
                createSchedule(bus28, ariana, hour, minute, DayOfWeek.MONDAY, ScheduleType.REGULAR);
            }
        }

        // Train schedules (every 30 minutes)
        for (int hour = 5; hour <= 23; hour++) {
            createSchedule(trainTGM, tunisVille, hour, 0, DayOfWeek.MONDAY, ScheduleType.REGULAR);
            createSchedule(trainTGM, tunisVille, hour, 30, DayOfWeek.MONDAY, ScheduleType.REGULAR);
            createSchedule(trainTGM, marsa, hour, 25, DayOfWeek.MONDAY, ScheduleType.REGULAR);
            createSchedule(trainTGM, marsa, hour, 55, DayOfWeek.MONDAY, ScheduleType.REGULAR);
        }

        // Weekend schedules
        createSchedule(metroLigne4, tunisMarine, 8, 0, DayOfWeek.SATURDAY, ScheduleType.REGULAR);
        createSchedule(metroLigne4, tunisMarine, 9, 0, DayOfWeek.SATURDAY, ScheduleType.REGULAR);
        createSchedule(metroLigne4, tunisMarine, 10, 0, DayOfWeek.SATURDAY, ScheduleType.REGULAR);

        System.out.println("Schedules created!");
    }

    private void createSchedule(TransportLine line, Stop stop, int hour, int minute,
                                DayOfWeek dayOfWeek, ScheduleType type) {
        Schedule schedule = new Schedule();
        schedule.setLine(line);
        schedule.setStop(stop);
        schedule.setDepartureTime(LocalTime.of(hour, minute));
        schedule.setDayOfWeek(dayOfWeek);
        schedule.setType(type);
        scheduleRepository.save(schedule);
    }

    private void seedTrafficAlerts() {
        System.out.println("Seeding traffic alerts...");

        TransportLine metroLigne4 = transportLineRepository.findByCode("METRO-4")
                .orElseThrow(() -> new RuntimeException("Line METRO-4 not found"));
        TransportLine bus28 = transportLineRepository.findByCode("BUS-28")
                .orElseThrow(() -> new RuntimeException("Line BUS-28 not found"));

        // Active alert for Metro
        TrafficAlert metroAlert = new TrafficAlert();
        metroAlert.setLine(metroLigne4);
        metroAlert.setType(AlertType.DELAY);
        metroAlert.setDescription("Maintenance works between Tunis Marine and Habib Thameur");
        metroAlert.setDelayMinutes(15);
        metroAlert.setStartTime(LocalDateTime.now().minusHours(2));
        metroAlert.setExpectedEndTime(LocalDateTime.now().plusHours(4));
        metroAlert.setIsActive(true);

        // Active alert for Bus
        TrafficAlert busAlert = new TrafficAlert();
        busAlert.setLine(bus28);
        busAlert.setType(AlertType.DISRUPTION);
        busAlert.setDescription("Road closure due to accident on Avenue Habib Bourguiba");
        busAlert.setDelayMinutes(20);
        busAlert.setStartTime(LocalDateTime.now().minusHours(1));
        busAlert.setExpectedEndTime(LocalDateTime.now().plusHours(2));
        busAlert.setIsActive(true);

        // Inactive alert (resolved)
        TrafficAlert resolvedAlert = new TrafficAlert();
        resolvedAlert.setLine(metroLigne4);
        resolvedAlert.setType(AlertType.DELAY);
        resolvedAlert.setDescription("Previous technical issue - RESOLVED");
        resolvedAlert.setDelayMinutes(0);
        resolvedAlert.setStartTime(LocalDateTime.now().minusDays(1));
        resolvedAlert.setExpectedEndTime(LocalDateTime.now().minusDays(1).plusHours(2));
        resolvedAlert.setIsActive(false);

        trafficAlertRepository.saveAll(Arrays.asList(metroAlert, busAlert, resolvedAlert));
        System.out.println("Traffic alerts created!");
    }
}
