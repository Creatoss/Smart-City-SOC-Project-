import { Injectable, Logger, OnModuleInit } from '@nestjs/common';
import {
  DashboardOverview,
  LineDelay,
  MonthlyAQI,
  AlertTypeCount,
  CityHealthIndex,
  MobilityStats,
  TimeRangeInput,
  Trend,
  EmergencyType,
  TimeRange,
  CongestionLevel , 
  PeakHour
} from '../schema/dashboard.schema';

@Injectable()
export class DashboardService implements OnModuleInit {
  private readonly logger = new Logger(DashboardService.name);
  private cachedOverview: DashboardOverview;
  private readonly metricsCache = new Map<string, any>();

  // Configuration des données simulées
  private readonly transportLines = [
    { id: 'L1', name: 'Nord-Sud Express', type: 'metro', stations: 15 },
    { id: 'L2', name: 'Est-Ouest', type: 'metro', stations: 12 },
    { id: 'L3', name: 'Circulaire', type: 'metro', stations: 20 },
    { id: 'L4', name: 'Université', type: 'tram', stations: 8 },
    { id: 'L5', name: 'Aéroport', type: 'train', stations: 5 },
    { id: 'L6', name: 'Industriel', type: 'bus', stations: 18 },
    { id: 'L7', name: 'Historique', type: 'tram', stations: 10 },
    { id: 'L8', name: 'Commercial', type: 'bus', stations: 14 },
    { id: 'L9', name: 'Résidentiel', type: 'bus', stations: 16 },
    { id: 'L10', name: 'Périphérique', type: 'metro', stations: 22 },
  ];

  onModuleInit() {
    this.logger.log('Initializing Dashboard Service...');
    this.initializeCache();
  }

  private initializeCache(): void {
    this.logger.log('Initializing Dashboard Service cache...');
    this.refreshAllMetrics();
    // Rafraîchir périodiquement les métriques
    setInterval(() => this.refreshAllMetrics(), 30000); // Toutes les 30 secondes
  }

  private refreshAllMetrics(): void {
    this.cachedOverview = this.calculateDashboardOverview();
    this.metricsCache.clear();
    this.logger.debug('Dashboard metrics refreshed');
  }

  getDashboardOverview(): DashboardOverview {
    if (!this.cachedOverview) {
      this.cachedOverview = this.calculateDashboardOverview();
    }
    return this.cachedOverview;
  }

  private calculateDashboardOverview(): DashboardOverview {
    const now = new Date();
    const fiveMinutesAgo = new Date(now.getTime() - 5 * 60000);

    // Calculs plus réalistes
    const activeAlerts = Math.floor(Math.random() * 40) + 5; // 5-45 alertes
    const mobilityScore = this.calculateMobilityScore();
    const airQualityScore = this.calculateAirQualityScore();
    const emergencyScore = this.calculateEmergencyResponseScore();
    
    return {
      timestamp: now.toISOString(),
      lastUpdate: fiveMinutesAgo.toISOString(),
      activeAlerts,
      mobilityScore,
      airQualityScore,
      emergencyResponseScore: emergencyScore,
      overallCityIndex: this.calculateOverallIndex(mobilityScore, airQualityScore, emergencyScore),
    };
  }

  getTopDelayedLines(limit: number): LineDelay[] {
    // Simulation réaliste des retards
    const delays = this.transportLines.map((line, index) => {
      const baseDelay = line.type === 'bus' ? 8 : line.type === 'tram' ? 5 : 3;
      const randomDelay = Math.random() * 15;
      const trafficFactor = index % 3 === 0 ? 1.5 : 1; // Heures de pointe simulées
      
      return {
        lineId: line.id,
        lineName: line.name,
        averageDelay: parseFloat((baseDelay + randomDelay * trafficFactor).toFixed(1)),
        delayTrend: this.getTrendForIndex(index),
        affectedStations: Array.from(
          { length: Math.min(3, line.stations) }, 
          (_, i) => `Station ${line.name.split(' ')[0]}-${i + 1}`
        ),
      };
    });

    return delays
      .sort((a, b) => b.averageDelay - a.averageDelay)
      .slice(0, limit);
  }

  getAverageAQIbyMonth(year: number): MonthlyAQI[] {
    const months = [
      'Janvier', 'Février', 'Mars', 'Avril', 'Mai', 'Juin',
      'Juillet', 'Août', 'Septembre', 'Octobre', 'Novembre', 'Décembre'
    ];

    // Simulation saisonnière réaliste
    return months.map((month, index) => {
      const seasonalFactor = index >= 5 && index <= 9 ? 1.2 : 1; // Été plus pollué
      const baseAQI = 45;
      const variation = (Math.random() * 20) - 10;
      const avg = baseAQI + variation * seasonalFactor;

      return {
        month,
        averageAQI: parseFloat(avg.toFixed(1)),
        minAQI: parseFloat((avg - Math.random() * 8).toFixed(1)),
        maxAQI: parseFloat((avg + Math.random() * 15).toFixed(1)),
        improvement: parseFloat(((Math.random() * 20) - 10).toFixed(1)), // -10 à +10%
      };
    });
  }

  getAlertsCountByType(): AlertTypeCount[] {
    const types = Object.values(EmergencyType);
    
    // Distribution réaliste des alertes
    const typeWeights = {
      [EmergencyType.ACCIDENT]: 0.35,
      [EmergencyType.MEDICAL]: 0.25,
      [EmergencyType.FIRE]: 0.15,
      [EmergencyType.SECURITY]: 0.10,
      [EmergencyType.INFRASTRUCTURE]: 0.10,
      [EmergencyType.OTHER]: 0.05,
    };

    const totalAlerts = Math.floor(Math.random() * 80) + 20; // 20-100 alertes totales

    return types.map(type => {
      const count = Math.floor(totalAlerts * typeWeights[type] * (0.8 + Math.random() * 0.4));
      return {
        type,
        count,
        trend: this.getRandomTrend(),
      };
    });
  }

  calculateCityHealthIndex(): CityHealthIndex {
    const components = [
      { name: 'Mobilité', score: this.calculateMobilityScore(), weight: 0.3 },
      { name: 'Qualité de l\'air', score: this.calculateAirQualityScore(), weight: 0.25 },
      { name: 'Réponse aux urgences', score: this.calculateEmergencyResponseScore(), weight: 0.25 },
      { name: 'Infrastructure', score: 70 + Math.random() * 25, weight: 0.15 },
      { name: 'Sécurité publique', score: 80 + Math.random() * 15, weight: 0.05 },
    ];

    const totalScore = components.reduce(
      (sum, comp) => sum + (comp.score * comp.weight),
      0
    );

    return {
      score: parseFloat(totalScore.toFixed(1)),
      trend: this.getRandomTrend(),
      lastUpdated: new Date().toISOString(),
      components: components.map(comp => ({
        ...comp,
        score: parseFloat(comp.score.toFixed(1)),
      })),
    };
  }

  getMobilityStats(timeRange?: TimeRangeInput): MobilityStats {
  // Simulation basée sur la plage de temps
  let baseTrips, baseDelay;
  
  switch(timeRange?.range) {
    case TimeRange.TODAY:
      baseTrips = 85000;
      baseDelay = 4.5;
      break;
    case TimeRange.LAST_7_DAYS:
      baseTrips = 600000;
      baseDelay = 5.2;
      break;
    case TimeRange.LAST_30_DAYS:
      baseTrips = 2500000;
      baseDelay = 6.0;
      break;
    default:
      baseTrips = 100000;
      baseDelay = 5.0;
  }

  const variation = 0.8 + Math.random() * 0.4;
  const calculatedDelay = baseDelay * variation;
  
  return {
    totalTripsToday: Math.floor(baseTrips * variation),
    averageDelay: parseFloat(calculatedDelay.toFixed(1)),
    delayedLinesCount: Math.floor(Math.random() * 8) + 3,
    peakHours: this.generatePeakHours(),
    congestionLevel: this.getCongestionLevel(calculatedDelay),
  };
}


  // Méthodes utilitaires
  private calculateMobilityScore(): number {
    // Score basé sur les retards moyens simulés
    const avgDelay = 5 + Math.random() * 10; // 5-15 minutes
    const score = 100 - (avgDelay * 4); // 0-4min = 100-84, 15min = 40
    return Math.max(40, Math.min(100, parseFloat(score.toFixed(1))));
  }

  private calculateAirQualityScore(): number {
    // Score basé sur AQI simulé
    const aqi = 30 + Math.random() * 70; // 30-100 AQI
    const score = 100 - aqi; // AQI 30 = score 70, AQI 100 = score 0
    return Math.max(0, Math.min(100, parseFloat(score.toFixed(1))));
  }

  private calculateEmergencyResponseScore(): number {
    // Score basé sur le temps de réponse simulé
    const responseTime = 4 + Math.random() * 8; // 4-12 minutes
    const score = 100 - (responseTime * 5); // 4min = 80, 12min = 40
    return Math.max(40, Math.min(100, parseFloat(score.toFixed(1))));
  }

  private calculateOverallIndex(mobility: number, airQuality: number, emergency: number): number {
    // Moyenne pondérée
    const weights = { mobility: 0.4, airQuality: 0.3, emergency: 0.3 };
    const total = (mobility * weights.mobility) + 
                  (airQuality * weights.airQuality) + 
                  (emergency * weights.emergency);
    return parseFloat(total.toFixed(1));
  }

  private getTrendForIndex(index: number): Trend {
    const hour = new Date().getHours();
    // Simulation: tendance meilleure en dehors des heures de pointe
    if ((hour >= 7 && hour <= 9) || (hour >= 17 && hour <= 19)) {
      // Heures de pointe: tendance à la détérioration
      return Math.random() > 0.7 ? Trend.WORSENING : Trend.STABLE;
    } else {
      // Hors heures de pointe: tendance à l'amélioration
      return Math.random() > 0.3 ? Trend.IMPROVING : Trend.STABLE;
    }
  }

  private getRandomTrend(): Trend {
    const rand = Math.random();
    if (rand < 0.4) return Trend.IMPROVING;
    if (rand < 0.8) return Trend.STABLE;
    return Trend.WORSENING;
  }

private generatePeakHours(): PeakHour[] {
  const peaks = [
    { hour: '07:00-09:00', intensity: 0.9 },
    { hour: '12:00-14:00', intensity: 0.6 },
    { hour: '17:00-19:00', intensity: 0.95 },
  ];
  
  return peaks.map(p => ({
    hour: p.hour,
    intensity: parseFloat((p.intensity * (0.9 + Math.random() * 0.2)).toFixed(2)),
  }));
}

    private getCongestionLevel(delay: number): CongestionLevel {
  if (delay < 3) return CongestionLevel.LOW;
  if (delay < 6) return CongestionLevel.MEDIUM;
  if (delay < 10) return CongestionLevel.HIGH;
  return CongestionLevel.SEVERE;
}
}
