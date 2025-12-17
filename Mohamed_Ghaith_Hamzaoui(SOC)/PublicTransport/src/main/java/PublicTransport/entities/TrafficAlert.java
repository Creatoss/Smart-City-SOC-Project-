package PublicTransport.entities;


import PublicTransport.enums.AlertType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "traffic_alerts")
@Getter
@Setter
public class TrafficAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "line_id")
    private TransportLine line;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertType type;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Integer delayMinutes = 0;

    @Column(nullable = false)
    private LocalDateTime startTime = LocalDateTime.now();

    private LocalDateTime expectedEndTime;

    @Column(nullable = false)
    private Boolean isActive = true;
}
