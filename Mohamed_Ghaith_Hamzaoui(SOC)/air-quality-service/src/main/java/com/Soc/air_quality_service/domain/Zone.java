package com.Soc.air_quality_service.domain;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "zones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"aqiMeasurements", "pollutantMeasurements"})
@EqualsAndHashCode(exclude = {"aqiMeasurements", "pollutantMeasurements"})
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "zone_code", unique = true, nullable = false, length = 20)
    private String zoneCode;

    @Column(name = "zone_name", nullable = false, length = 100)
    private String zoneName;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "zone", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<AQIMeasurement> aqiMeasurements = new ArrayList<>();

    @OneToMany(mappedBy = "zone", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PollutantMeasurement> pollutantMeasurements = new ArrayList<>();

    // Constructeur personnalisé pour le Builder
    @Builder
    public Zone(String zoneCode, String zoneName, BigDecimal latitude, BigDecimal longitude) {
        this.zoneCode = zoneCode;
        this.zoneName = zoneName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.createdAt = LocalDateTime.now();
        this.aqiMeasurements = new ArrayList<>();
        this.pollutantMeasurements = new ArrayList<>();
    }

    // Méthodes utilitaires
    public void addAqiMeasurement(AQIMeasurement measurement) {
        aqiMeasurements.add(measurement);
        measurement.setZone(this);
    }

    public void addPollutantMeasurement(PollutantMeasurement measurement) {
        pollutantMeasurements.add(measurement);
        measurement.setZone(this);
    }
}
