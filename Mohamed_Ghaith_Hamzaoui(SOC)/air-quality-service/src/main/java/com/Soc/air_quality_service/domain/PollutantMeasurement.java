package com.Soc.air_quality_service.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pollutant_measurements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "zone")
public class PollutantMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id", nullable = false)
    private Zone zone;

    @Column(name = "pollutant_type", nullable = false, length = 20)
    private String pollutantType;

    @Column(name = "concentration", nullable = false, precision = 8, scale = 3)
    private BigDecimal concentration;

    @Column(nullable = false, length = 10)
    private String unit;

    @Column(name = "measurement_time", nullable = false)
    private LocalDateTime measurementTime;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructeurs pour Builder
    @Builder
    public PollutantMeasurement(Zone zone, String pollutantType, BigDecimal concentration,
                                String unit, LocalDateTime measurementTime) {
        this.zone = zone;
        this.pollutantType = pollutantType;
        this.concentration = concentration;
        this.unit = unit;
        this.measurementTime = measurementTime;
        this.createdAt = LocalDateTime.now();
    }

    @Builder
    public PollutantMeasurement(Zone zone, String pollutantType, double concentration,
                                String unit, LocalDateTime measurementTime) {
        this(zone, pollutantType, BigDecimal.valueOf(concentration), unit, measurementTime);
    }

    // Méthode utilitaire
    public String getPollutantFullName() {
        return switch (pollutantType) {
            case "PM2.5" -> "Particules fines (PM2.5)";
            case "PM10" -> "Particules (PM10)";
            case "NO2" -> "Dioxyde d'azote (NO₂)";
            case "CO2" -> "Dioxyde de carbone (CO₂)";
            case "O3" -> "Ozone (O₃)";
            default -> pollutantType;
        };
    }
}