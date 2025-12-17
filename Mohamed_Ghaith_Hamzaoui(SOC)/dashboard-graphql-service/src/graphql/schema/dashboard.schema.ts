import { Field, ObjectType, Int, Float, registerEnumType, InputType } from '@nestjs/graphql';

// Enums
export enum Trend {
  IMPROVING = 'IMPROVING',
  STABLE = 'STABLE',
  WORSENING = 'WORSENING',
  UNKNOWN = 'UNKNOWN',
}

export enum CongestionLevel {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  SEVERE = 'SEVERE',
}

export enum EmergencyType {
  ACCIDENT = 'ACCIDENT',
  FIRE = 'FIRE',
  MEDICAL = 'MEDICAL',
  SECURITY = 'SECURITY',
  INFRASTRUCTURE = 'INFRASTRUCTURE',
  OTHER = 'OTHER',
}

export enum TimeRange {
  TODAY = 'TODAY',
  LAST_7_DAYS = 'LAST_7_DAYS',
  LAST_30_DAYS = 'LAST_30_DAYS',
  THIS_MONTH = 'THIS_MONTH',
  THIS_YEAR = 'THIS_YEAR',
  CUSTOM = 'CUSTOM',
}

// Register enums for GraphQL
registerEnumType(Trend, { name: 'Trend' });
registerEnumType(CongestionLevel, { name: 'CongestionLevel' });
registerEnumType(EmergencyType, { name: 'EmergencyType' });
registerEnumType(TimeRange, { name: 'TimeRange' });

// Input Types (pour les arguments)
@InputType()  
export class TimeRangeInput {
  @Field(() => TimeRange)
  range: TimeRange;

  @Field({ nullable: true })
  startDate?: string;

  @Field({ nullable: true })
  endDate?: string;
}

// Object Types (pour les retours)
@ObjectType()
export class DashboardOverview {
  @Field()
  timestamp: string;

  @Field()
  lastUpdate: string;

  @Field(() => Int)
  activeAlerts: number;

  @Field(() => Float)
  mobilityScore: number;

  @Field(() => Float)
  airQualityScore: number;

  @Field(() => Float)
  emergencyResponseScore: number;

  @Field(() => Float)
  overallCityIndex: number;
}

@ObjectType()
export class LineDelay {
  @Field()
  lineId: string;

  @Field()
  lineName: string;

  @Field(() => Float)
  averageDelay: number;

  @Field(() => Trend)
  delayTrend: Trend;

  @Field(() => [String])
  affectedStations: string[];
}

@ObjectType()
export class MonthlyAQI {
  @Field()
  month: string;

  @Field(() => Float)
  averageAQI: number;

  @Field(() => Float)
  minAQI: number;

  @Field(() => Float)
  maxAQI: number;

  @Field(() => Float)
  improvement: number;
}

@ObjectType()
export class AlertTypeCount {
  @Field(() => EmergencyType)
  type: EmergencyType;

  @Field(() => Int)
  count: number;

  @Field(() => Trend)
  trend: Trend;
}

@ObjectType()
export class CityHealthIndex {
  @Field(() => Float)
  score: number;

  @Field(() => Trend)
  trend: Trend;

  @Field()
  lastUpdated: string;

  @Field(() => [ComponentScore])
  components: ComponentScore[];
}

@ObjectType()
export class ComponentScore {
  @Field()
  name: string;

  @Field(() => Float)
  score: number;

  @Field(() => Float)
  weight: number;
}

@ObjectType()
export class PeakHour {
  @Field()
  hour: string;

  @Field(() => Float)
  intensity: number;
}

@ObjectType()
export class MobilityStats {
  @Field(() => Int)
  totalTripsToday: number;

  @Field(() => Float)
  averageDelay: number;

  @Field(() => Int)
  delayedLinesCount: number;

  @Field(() => [PeakHour])
  peakHours: PeakHour[];

  @Field(() => CongestionLevel)
  congestionLevel: CongestionLevel;
}
