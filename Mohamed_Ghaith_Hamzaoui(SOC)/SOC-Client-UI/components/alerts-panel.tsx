"use client"

import { useState, useEffect } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Spinner } from "@/components/ui/spinner"
import { AlertCircle, AlertTriangle, Heart, Zap } from "lucide-react"

interface AlertCount {
  type: string
  count: number
  trend: "IMPROVING" | "STABLE" | "WORSENING"
}

export function AlertsPanel() {
  const [alerts, setAlerts] = useState<AlertCount[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const fetchAlerts = async () => {
      try {
        const query = `
          query AlertsCountByType {
            alertsCountByType {
              type
              count
              trend
            }
          }
        `

        const response = await fetch("http://localhost:8080/graphql", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ query }),
        })

        if (!response.ok) throw new Error("Failed to fetch alerts")

        const data = await response.json()
        if (data.data?.alertsCountByType) {
          setAlerts(data.data.alertsCountByType)
        }
      } catch (err) {
        setError(err instanceof Error ? err.message : "Unknown error")
      } finally {
        setLoading(false)
      }
    }

    fetchAlerts()
    const interval = setInterval(fetchAlerts, 30000)
    return () => clearInterval(interval)
  }, [])

  const getAlertIcon = (type: string) => {
    switch (type) {
      case "MEDICAL":
        return <Heart className="w-5 h-5" />
      case "FIRE":
        return <AlertTriangle className="w-5 h-5" />
      default:
        return <Zap className="w-5 h-5" />
    }
  }

  const getAlertColor = (type: string) => {
    switch (type) {
      case "MEDICAL":
        return "text-destructive"
      case "FIRE":
        return "text-warning"
      default:
        return "text-accent"
    }
  }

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
            <p className="font-semibold">Error Loading Alerts</p>
            <p className="text-sm text-muted-foreground">{error}</p>
          </div>
        </CardContent>
      </Card>
    )
  }

  return (
    <div className="space-y-4">
      <Card>
        <CardHeader>
          <CardTitle>Active Alerts (gRPC Service)</CardTitle>
          <CardDescription>Emergency and incident tracking by category</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {alerts.length === 0 ? (
              <p className="text-sm text-muted-foreground col-span-full">No active alerts</p>
            ) : (
              alerts.map((alert) => (
                <div key={alert.type} className="p-4 rounded-lg border border-border/50 hover:bg-card/50 transition">
                  <div className="flex items-center gap-3 mb-2">
                    <div className={`${getAlertColor(alert.type)}`}>{getAlertIcon(alert.type)}</div>
                    <p className="font-medium text-foreground">{alert.type}</p>
                  </div>
                  <div className="flex items-end justify-between">
                    <div>
                      <p className="text-3xl font-bold text-foreground">{alert.count}</p>
                      <p className="text-xs text-muted-foreground mt-1">Active incidents</p>
                    </div>
                    <p
                      className={`text-xs font-medium ${
                        alert.trend === "IMPROVING"
                          ? "text-success"
                          : alert.trend === "WORSENING"
                            ? "text-destructive"
                            : "text-warning"
                      }`}
                    >
                      {alert.trend}
                    </p>
                  </div>
                </div>
              ))
            )}
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
