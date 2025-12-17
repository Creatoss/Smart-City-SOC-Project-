"use client"

import { useState, useEffect } from "react"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Spinner } from "@/components/ui/spinner"
import { AlertCircle } from "lucide-react"

interface DashboardMetrics {
  timestamp: string
  activeAlerts: number
  mobilityScore: number
  airQualityScore: number
  emergencyResponseScore: number
  overallCityIndex: number
}

export function Dashboard() {
  const [metrics, setMetrics] = useState<DashboardMetrics | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        const query = `
          query DashboardOverview {
            dashboardOverview {
              timestamp
              lastUpdate
              activeAlerts
              mobilityScore
              airQualityScore
              emergencyResponseScore
              overallCityIndex
            }
          }
        `

        const response = await fetch("http://localhost:8080/graphql", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ query }),
        })

        if (!response.ok) throw new Error("Failed to fetch dashboard data")

        const data = await response.json()
        if (data.data?.dashboardOverview) {
          setMetrics(data.data.dashboardOverview)
        }
      } catch (err) {
        setError(err instanceof Error ? err.message : "Unknown error")
      } finally {
        setLoading(false)
      }
    }

    fetchDashboard()
    const interval = setInterval(fetchDashboard, 30000)
    return () => clearInterval(interval)
  }, [])

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <Spinner className="size-8" />
      </div>
    )
  }

  if (error) {
    return (
      <Card className="border-destructive/50 bg-destructive/10">
        <CardContent className="pt-6 flex items-center gap-3">
          <AlertCircle className="w-5 h-5 text-destructive" />
          <div>
            <p className="font-semibold text-foreground">Error Loading Dashboard</p>
            <p className="text-sm text-muted-foreground">{error}</p>
          </div>
        </CardContent>
      </Card>
    )
  }

  if (!metrics) return null

  const scoreColor = (score: number) => {
    if (score >= 75) return "text-success"
    if (score >= 50) return "text-warning"
    return "text-destructive"
  }

  const scoreIndicator = (score: number) => (score >= 75 ? "✓" : score >= 50 ? "→" : "⚠")

  return (
    <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-5">
      {/* Overall City Index */}
      <Card className="border-primary/30 bg-gradient-to-br from-primary/10 to-primary/5 lg:col-span-2">
        <CardHeader className="pb-3">
          <CardTitle className="text-sm font-medium text-muted-foreground">Overall City Index</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex items-end gap-4">
            <div>
              <div className={`text-4xl font-bold ${scoreColor(metrics.overallCityIndex)}`}>
                {metrics.overallCityIndex.toFixed(1)}
              </div>
              <p className="text-xs text-muted-foreground mt-1">out of 100</p>
            </div>
            <div className={`text-2xl ${scoreColor(metrics.overallCityIndex)}`}>
              {scoreIndicator(metrics.overallCityIndex)}
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Active Alerts */}
      <Card className="border-warning/30 bg-gradient-to-br from-warning/10 to-warning/5">
        <CardHeader className="pb-3">
          <CardTitle className="text-sm font-medium text-muted-foreground">Active Alerts</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="text-3xl font-bold text-warning">{metrics.activeAlerts}</div>
          <p className="text-xs text-muted-foreground mt-2">Ongoing incidents</p>
        </CardContent>
      </Card>

      {/* Mobility Score */}
      <Card className="border-accent/30 bg-gradient-to-br from-accent/10 to-accent/5">
        <CardHeader className="pb-3">
          <CardTitle className="text-sm font-medium text-muted-foreground">Mobility</CardTitle>
        </CardHeader>
        <CardContent>
          <div className={`text-3xl font-bold ${scoreColor(metrics.mobilityScore)}`}>
            {metrics.mobilityScore.toFixed(0)}
          </div>
          <p className="text-xs text-muted-foreground mt-2">Transport status</p>
        </CardContent>
      </Card>

      {/* Air Quality Score */}
      <Card className="border-accent-alt/30 bg-gradient-to-br from-accent-alt/10 to-accent-alt/5">
        <CardHeader className="pb-3">
          <CardTitle className="text-sm font-medium text-muted-foreground">Air Quality</CardTitle>
        </CardHeader>
        <CardContent>
          <div className={`text-3xl font-bold ${scoreColor(metrics.airQualityScore)}`}>
            {metrics.airQualityScore.toFixed(0)}
          </div>
          <p className="text-xs text-muted-foreground mt-2">Air index</p>
        </CardContent>
      </Card>

      {/* Emergency Response Score */}
      <Card className="border-destructive/30 bg-gradient-to-br from-destructive/10 to-destructive/5">
        <CardHeader className="pb-3">
          <CardTitle className="text-sm font-medium text-muted-foreground">Emergency</CardTitle>
        </CardHeader>
        <CardContent>
          <div className={`text-3xl font-bold ${scoreColor(metrics.emergencyResponseScore)}`}>
            {metrics.emergencyResponseScore.toFixed(0)}
          </div>
          <p className="text-xs text-muted-foreground mt-2">Response score</p>
        </CardContent>
      </Card>
    </div>
  )
}
