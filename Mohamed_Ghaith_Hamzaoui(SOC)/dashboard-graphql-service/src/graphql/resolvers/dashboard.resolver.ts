import { Resolver, Query, Args, Int } from '@nestjs/graphql';
import { DashboardService } from '../services/dashboard.service';
import {
  DashboardOverview,
  LineDelay,
  MonthlyAQI,
  AlertTypeCount,
  CityHealthIndex,
  MobilityStats,
  TimeRangeInput,
} from '../schema/dashboard.schema';

@Resolver()
export class DashboardResolver {
  constructor(private readonly dashboardService: DashboardService) {}

  @Query(() => DashboardOverview)
  async dashboardOverview(): Promise<DashboardOverview> {
    return this.dashboardService.getDashboardOverview();
  }

  @Query(() => [LineDelay])
  async topDelayedLines(
    @Args('limit', { type: () => Int, nullable: true, defaultValue: 5 })
    limit: number,
  ): Promise<LineDelay[]> {
    return this.dashboardService.getTopDelayedLines(limit);
  }

  @Query(() => [MonthlyAQI])
  async averageAQIbyMonth(
    @Args('year', { type: () => Int, nullable: true, defaultValue: 2024 })
    year: number,
  ): Promise<MonthlyAQI[]> {
    return this.dashboardService.getAverageAQIbyMonth(year);
  }

  @Query(() => [AlertTypeCount])
  async alertsCountByType(): Promise<AlertTypeCount[]> {
    return this.dashboardService.getAlertsCountByType();
  }

  @Query(() => CityHealthIndex)
  async cityHealthIndex(): Promise<CityHealthIndex> {
    return this.dashboardService.calculateCityHealthIndex();
  }

  @Query(() => MobilityStats)
  async mobilityStats(
    @Args('timeRange', { type: () => TimeRangeInput, nullable: true })
    timeRange?: TimeRangeInput,  // <-- Ici TimeRangeInput est utilisé comme argument
  ): Promise<MobilityStats> {
    return this.dashboardService.getMobilityStats(timeRange);
  }
}
