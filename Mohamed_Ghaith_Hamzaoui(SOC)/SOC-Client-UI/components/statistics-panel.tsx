"use client"

import { useState, useEffect } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Spinner } from "@/components/ui/spinner"
import { AlertCircle } from "lucide-react"

interface CityHealth {
  score: number
  trend: "IMPROVING" | "STABLE" | "WORSENING"
  lastUpdated: string
  components: Array<{
    name: string
    score: number
    weight: number
  }>
}

export function StatisticsPanel() {
  const [health, setHealth] = useState<CityHealth | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const query = `
          query CityHealthIndex {
            cityHealthIndex {
              score
              trend
              lastUpdated
              components {
                name
                score
                weight
              }
            }
          }
        `

        const response = await fetch("http://localhost:8080/graphql", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ query }),
        })

        if (!response.ok) throw new Error("Failed to fetch statistics")

        const data = await response.json()
        if (data.data?.cityHealthIndex) {
          setHealth(data.data.cityHealthIndex)
        }
      } catch (err) {
        setError(err instanceof Error ? err.message : "Unknown error")
      } finally {
        setLoading(false)
      }
    }

    fetchStats()
    const interval = setInterval(fetchStats, 60000)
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
            <p className="font-semibold">Error Loading Statistics</p>
            <p className="text-sm text-muted-foreground">{error}</p>
          </div>
        </CardContent>
      </Card>
    )
  }

  if (!health) return null

  return (
    <div className="space-y-4">
      <Card>
        <CardHeader>
          <CardTitle>City Health Index (GraphQL Service)</CardTitle>
          <CardDescription>Comprehensive urban metrics and component breakdown</CardDescription>
        </CardHeader>
        <CardContent className="space-y-6">
          <div className="p-6 rounded-lg border border-primary/30 bg-gradient-to-br from-primary/10 to-primary/5">
            <p className="text-sm text-muted-foreground mb-2">Overall Health Score</p>
            <div className="flex items-end gap-4 mb-4">
              <div>
                <div className="text-5xl font-bold text-primary">{health.score.toFixed(1)}</div>
                <p className="text-xs text-muted-foreground mt-1">out of 100</p>
              </div>
              <div>
                <p
                  className={`text-sm font-medium ${
                    health.trend === "IMPROVING"
                      ? "text-success"
                      : health.trend === "WORSENING"
                        ? "text-destructive"
                        : "text-warning"
                  }`}
                >
                  Trend: {health.trend}
                </p>
                <p className="text-xs text-muted-foreground">{health.lastUpdated}</p>
              </div>
            </div>
            <div className="w-full h-2 bg-muted rounded-full overflow-hidden">
              <div className="h-full bg-primary transition-all" style={{ width: `${Math.min(health.score, 100)}%` }} />
            </div>
          </div>

          <div className="space-y-3">
            <h3 className="font-semibold text-foreground">Component Breakdown</h3>
            {health.components.map((component) => (
              <div key={component.name} className="space-y-2">
                <div className="flex items-center justify-between">
                  <p className="text-sm font-medium text-foreground">{component.name}</p>
                  <div className="flex items-center gap-2">
                    <span className="text-sm font-bold text-foreground">{component.score.toFixed(0)}</span>
                    <span className="text-xs text-muted-foreground">
                      ({(component.weight * 100).toFixed(0)}% weight)
                    </span>
                  </div>
                </div>
                <div className="h-2 bg-muted rounded-full overflow-hidden">
                  <div
                    className="h-full bg-accent rounded-full transition-all"
                    style={{ width: `${Math.min(component.score, 100)}%` }}
                  />
                </div>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
