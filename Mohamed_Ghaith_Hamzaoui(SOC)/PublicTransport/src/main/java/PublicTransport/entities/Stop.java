package PublicTransport.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stops")
@Getter
@Setter
public class Stop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code; // Ex: "STOP-123"

    @Column(nullable = false)
    private String name; // Ex: "Gare Centrale"

    @Embedded
    private Location location;

    @OneToMany(mappedBy = "stop", cascade = CascadeType.ALL)
    private List<LineStop> lines = new ArrayList<>();

    @OneToMany(mappedBy = "stop", cascade = CascadeType.ALL)
    private List<Schedule> schedules = new ArrayList<>();
}
