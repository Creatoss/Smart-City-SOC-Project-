package PublicTransport.entities;

import PublicTransport.enums.TrafficStatus;
import PublicTransport.enums.TransportType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "transport_lines")
@Getter
@Setter
public class TransportLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code; // Ex: "BUS-42", "METRO-1"

    @Column(nullable = false)
    private String name; // Ex: "Ligne 42 - Centre-Ville"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransportType type; // BUS, METRO, TRAIN

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TrafficStatus status = TrafficStatus.NORMAL;

    @OneToMany(mappedBy = "line", cascade = CascadeType.ALL)
    @OrderBy("sequence ASC")
    private List<LineStop> stops = new ArrayList<>();

    @OneToMany(mappedBy = "line", cascade = CascadeType.ALL)
    private List<Schedule> schedules = new ArrayList<>();

    private String operator;
    private String color;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
