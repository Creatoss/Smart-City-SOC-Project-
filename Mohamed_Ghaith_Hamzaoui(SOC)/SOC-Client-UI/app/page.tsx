"use client"

import { useState } from "react"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { TrendingUp, AlertTriangle, Wind, Bus, Zap } from "lucide-react"
import { Dashboard } from "@/components/dashboard"
import { TransportOverview } from "@/components/transport-overview"
import { AirQualityPanel } from "@/components/air-quality-panel"
import { AlertsPanel } from "@/components/alerts-panel"
import { StatisticsPanel } from "@/components/statistics-panel"
import { TransportManagementTabs } from "@/components/transport/management-tabs"

export default function Home() {
  const [activeTab, setActiveTab] = useState("overview")

  return (
    <div className="min-h-screen bg-background">
      {/* Header */}
      <header className="border-b border-border bg-card/50 backdrop-blur-md sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 md:px-6 py-4 flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold text-foreground">Smart City Platform</h1>
            <p className="text-sm text-muted-foreground mt-1">Integrated Urban Services Management</p>
          </div>
          <div className="flex items-center gap-2 text-sm">
            <div className="w-2 h-2 bg-success rounded-full animate-pulse" />
            <span className="text-muted-foreground">Gateway Active</span>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 md:px-6 py-8">
        <Tabs value={activeTab} onValueChange={setActiveTab} className="space-y-6">
          <TabsList className="grid w-full grid-cols-6 lg:w-auto">
            <TabsTrigger value="overview" className="gap-2">
              <Zap className="w-4 h-4" />
              <span className="hidden sm:inline">Overview</span>
            </TabsTrigger>
            <TabsTrigger value="transport" className="gap-2">
              <Bus className="w-4 h-4" />
              <span className="hidden sm:inline">Transport</span>
            </TabsTrigger>
            <TabsTrigger value="manage" className="gap-2">
              <Bus className="w-4 h-4" />
              <span className="hidden sm:inline">Manage</span>
            </TabsTrigger>
            <TabsTrigger value="air" className="gap-2">
              <Wind className="w-4 h-4" />
              <span className="hidden sm:inline">Air</span>
            </TabsTrigger>
            <TabsTrigger value="alerts" className="gap-2">
              <AlertTriangle className="w-4 h-4" />
              <span className="hidden sm:inline">Alerts</span>
            </TabsTrigger>
            <TabsTrigger value="stats" className="gap-2">
              <TrendingUp className="w-4 h-4" />
              <span className="hidden sm:inline">Stats</span>
            </TabsTrigger>
          </TabsList>

          <TabsContent value="overview" className="space-y-6">
            <Dashboard />
          </TabsContent>

          <TabsContent value="transport" className="space-y-6">
            <TransportOverview />
          </TabsContent>

          <TabsContent value="manage" className="space-y-6">
            <TransportManagementTabs />
          </TabsContent>

          <TabsContent value="air" className="space-y-6">
            <AirQualityPanel />
          </TabsContent>

          <TabsContent value="alerts" className="space-y-6">
            <AlertsPanel />
          </TabsContent>

          <TabsContent value="stats" className="space-y-6">
            <StatisticsPanel />
          </TabsContent>
        </Tabs>
      </main>

      {/* Footer */}
      <footer className="border-t border-border bg-card/30 mt-12">
        <div className="max-w-7xl mx-auto px-4 md:px-6 py-6 text-center text-sm text-muted-foreground">
          <p>Smart City Platform • Connected Services • Gateway: localhost:8080</p>
        </div>
      </footer>
    </div>
  )
}
