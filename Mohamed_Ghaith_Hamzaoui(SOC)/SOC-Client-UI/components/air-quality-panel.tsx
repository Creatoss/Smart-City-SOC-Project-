"use client"

import { useState } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Spinner } from "@/components/ui/spinner"
import { AlertCircle, Wind } from "lucide-react"

interface AQIData {
  zoneName: string
  AQIValue: number
  healthLevel: string
  timestamp: string
}

const ZONES = ["Paris Centre", "La Défense", "Montmartre"]

export function AirQualityPanel() {
  const [zoneData, setZoneData] = useState<AQIData | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [selectedZone, setSelectedZone] = useState("Paris Centre")

  const fetchAirQuality = async (zone: string) => {
    setLoading(true)
    setError(null)

    try {
      const soapBody = `
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:air="http://example.com/airquality/ws">
          <soapenv:Body>
            <air:GetAQIRequest>
              <air:zoneName>${zone}</air:zoneName>
            </air:GetAQIRequest>
          </soapenv:Body>
        </soapenv:Envelope>
      `

      const response = await fetch("http://localhost:8080/ws", {
        method: "POST",
        headers: {
          "Content-Type": "text/xml;charset=UTF-8",
          SOAPAction: "",
        },
        body: soapBody,
      })

      if (!response.ok) throw new Error("Failed to fetch air quality data")

      const text = await response.text()

      // Parse XML response
      const parser = new DOMParser()
      const xmlDoc = parser.parseFromString(text, "text/xml")

      const zoneName = xmlDoc.querySelector("ns2\\:zoneName, zoneName")?.textContent || zone
      const aqiValue = Number.parseFloat(xmlDoc.querySelector("ns2\\:AQIValue, AQIValue")?.textContent || "0")
      const healthLevel = xmlDoc.querySelector("ns2\\:healthLevel, healthLevel")?.textContent || "Unknown"
      const timestamp = xmlDoc.querySelector("ns2\\:timestamp, timestamp")?.textContent || new Date().toISOString()

      setZoneData({ zoneName, AQIValue: aqiValue, healthLevel, timestamp })
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    } finally {
      setLoading(false)
    }
  }

  const getAQIColor = (aqi: number) => {
    if (aqi <= 50) return "text-success"
    if (aqi <= 100) return "text-warning"
    return "text-destructive"
  }

  const getAQILabel = (aqi: number) => {
    if (aqi <= 50) return "Good"
    if (aqi <= 100) return "Moderate"
    if (aqi <= 150) return "Unhealthy for Sensitive Groups"
    return "Unhealthy"
  }

  return (
    <div className="space-y-4">
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Wind className="w-5 h-5 text-accent-alt" />
            Air Quality Index (SOAP Service)
          </CardTitle>
          <CardDescription>Real-time air quality monitoring by zone</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="flex gap-2 flex-wrap">
            {ZONES.map((zone) => (
              <Button
                key={zone}
                variant={selectedZone === zone ? "default" : "outline"}
                size="sm"
                onClick={() => {
                  setSelectedZone(zone)
                  fetchAirQuality(zone)
                }}
                disabled={loading}
              >
                {zone}
              </Button>
            ))}
          </div>

          {loading && (
            <div className="flex items-center justify-center py-8">
              <Spinner className="size-8" />
            </div>
          )}

          {error && (
            <div className="flex items-center gap-3 p-4 rounded-lg bg-destructive/10 border border-destructive/50">
              <AlertCircle className="w-5 h-5 text-destructive flex-shrink-0" />
              <div>
                <p className="font-semibold text-foreground">Error Loading Data</p>
                <p className="text-sm text-muted-foreground">{error}</p>
              </div>
            </div>
          )}

          {zoneData && !loading && (
            <div className="space-y-4">
              <div className="p-4 rounded-lg border border-border/50 bg-card/50">
                <p className="text-sm text-muted-foreground mb-2">Zone: {zoneData.zoneName}</p>
                <div className="flex items-end gap-4 mb-3">
                  <div>
                    <div className={`text-5xl font-bold ${getAQIColor(zoneData.AQIValue)}`}>
                      {zoneData.AQIValue.toFixed(0)}
                    </div>
                    <p className="text-xs text-muted-foreground mt-1">Air Quality Index</p>
                  </div>
                  <div className="flex-1">
                    <p className="text-sm font-semibold text-foreground">{getAQILabel(zoneData.AQIValue)}</p>
                    <p className="text-xs text-muted-foreground">Health Level: {zoneData.healthLevel}</p>
                  </div>
                </div>
                <div className="w-full h-2 bg-muted rounded-full overflow-hidden">
                  <div
                    className={`h-full transition-all ${getAQIColor(zoneData.AQIValue)}`}
                    style={{ width: `${Math.min(zoneData.AQIValue / 5, 100)}%` }}
                  />
                </div>
              </div>
            </div>
          )}

          {!zoneData && !loading && !error && (
            <p className="text-sm text-muted-foreground text-center py-8">Select a zone to view air quality data</p>
          )}
        </CardContent>
      </Card>
    </div>
  )
}
