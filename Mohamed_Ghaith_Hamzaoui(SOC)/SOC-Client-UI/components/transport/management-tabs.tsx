"use client"

import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { LinesManagement } from "./lines-management"
import { StopsManagement } from "./stops-management"
import { AlertsManagement } from "./alerts-management"
import { Bus, MapPin, AlertTriangle } from "lucide-react"

export function TransportManagementTabs() {
  return (
    <Tabs defaultValue="lines" className="w-full">
      <TabsList className="grid w-full grid-cols-3">
        <TabsTrigger value="lines" className="gap-2">
          <Bus className="w-4 h-4" />
          <span className="hidden sm:inline">Lines</span>
        </TabsTrigger>
        <TabsTrigger value="stops" className="gap-2">
          <MapPin className="w-4 h-4" />
          <span className="hidden sm:inline">Stops</span>
        </TabsTrigger>
        <TabsTrigger value="alerts" className="gap-2">
          <AlertTriangle className="w-4 h-4" />
          <span className="hidden sm:inline">Alerts</span>
        </TabsTrigger>
      </TabsList>

      <TabsContent value="lines" className="mt-6">
        <LinesManagement />
      </TabsContent>

      <TabsContent value="stops" className="mt-6">
        <StopsManagement />
      </TabsContent>

      <TabsContent value="alerts" className="mt-6">
        <AlertsManagement />
      </TabsContent>
    </Tabs>
  )
}
