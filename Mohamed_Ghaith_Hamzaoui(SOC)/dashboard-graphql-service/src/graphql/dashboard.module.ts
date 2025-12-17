import { Module } from '@nestjs/common';
import { DashboardResolver } from './resolvers/dashboard.resolver';
import { DashboardService } from './services/dashboard.service';


@Module({
  providers: [
    DashboardResolver,
    DashboardService,
  ],
  exports: [DashboardService],
})
export class DashboardModule {}
