package com.Soc.air_quality_service.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "aqi_measurements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "zone")
public class AQIMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id", nullable = false)
    private Zone zone;

    @Column(name = "aqi_value", nullable = false)
    private Integer aqiValue;

    @Column(name = "health_level", nullable = false, length = 50)
    private String healthLevel;

    @Column(name = "measurement_time", nullable = false)
    private LocalDateTime measurementTime;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructeur pour Builder
    @Builder
    public AQIMeasurement(Zone zone, Integer aqiValue, String healthLevel, LocalDateTime measurementTime) {
        this.zone = zone;
        this.aqiValue = aqiValue;
        this.healthLevel = healthLevel;
        this.measurementTime = measurementTime;
        this.createdAt = LocalDateTime.now();
    }

    // Méthode statique utilitaire
    public static String determineHealthLevel(int aqiValue) {
        if (aqiValue <= 50) return "Bon";
        if (aqiValue <= 100) return "Modéré";
        if (aqiValue <= 150) return "Malsain pour les groupes sensibles";
        if (aqiValue <= 200) return "Malsain";
        if (aqiValue <= 300) return "Très malsain";
        return "Dangereux";
    }
}