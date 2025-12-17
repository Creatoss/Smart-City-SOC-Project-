"use client"

import { useState, useEffect } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Spinner } from "@/components/ui/spinner"
import { AlertCircle, Clock } from "lucide-react"

interface LineDelay {
  lineId: string
  lineName: string
  averageDelay: number
  delayTrend: "IMPROVING" | "STABLE" | "WORSENING"
  affectedStations: string[]
}

export function TransportOverview() {
  const [lines, setLines] = useState<LineDelay[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const fetchTransport = async () => {
      try {
        const query = `
          query TopDelayedLines {
            topDelayedLines(limit: 5) {
              lineId
              lineName
              averageDelay
              delayTrend
              affectedStations
            }
          }
        `

        const response = await fetch("http://localhost:8080/graphql", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ query }),
        })

        if (!response.ok) throw new Error("Failed to fetch transport data")

        const data = await response.json()
        if (data.data?.topDelayedLines) {
          setLines(data.data.topDelayedLines)
        }
      } catch (err) {
        setError(err instanceof Error ? err.message : "Unknown error")
      } finally {
        setLoading(false)
      }
    }

    fetchTransport()
    const interval = setInterval(fetchTransport, 30000)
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
            <p className="font-semibold">Error Loading Transport Data</p>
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
          <CardTitle>Transport Lines Status</CardTitle>
          <CardDescription>Most impacted lines by average delay</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="space-y-3">
            {lines.length === 0 ? (
              <p className="text-sm text-muted-foreground">No delayed lines reported</p>
            ) : (
              lines.map((line) => (
                <div
                  key={line.lineId}
                  className="flex items-center justify-between p-3 rounded-lg border border-border/50 hover:bg-card/50 transition"
                >
                  <div className="flex items-center gap-3">
                    <div className="flex-shrink-0 w-10 h-10 rounded-lg bg-accent/20 flex items-center justify-center font-bold text-sm text-accent">
                      {line.lineId}
                    </div>
                    <div>
                      <p className="font-medium text-foreground">{line.lineName}</p>
                      <p className="text-xs text-muted-foreground">{line.affectedStations.length} affected stations</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <div className="text-right">
                      <p className="font-semibold text-foreground flex items-center gap-1">
                        <Clock className="w-4 h-4" />
                        {line.averageDelay}m
                      </p>
                      <p
                        className={`text-xs ${
                          line.delayTrend === "IMPROVING"
                            ? "text-success"
                            : line.delayTrend === "WORSENING"
                              ? "text-destructive"
                              : "text-warning"
                        }`}
                      >
                        {line.delayTrend}
                      </p>
                    </div>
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
