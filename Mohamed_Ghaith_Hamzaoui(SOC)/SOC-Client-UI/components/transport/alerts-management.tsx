"use client"

import { useState, useEffect } from "react"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { Spinner } from "@/components/ui/spinner"
import { AlertCircle, Plus, RefreshCw, Trash2, Clock } from "lucide-react"
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"

interface TrafficAlert {
  id: number
  type: "DELAY" | "ACCIDENT" | "MAINTENANCE"
  description: string
  delayMinutes: number
  startTime: string
  expectedEndTime: string
  isActive: boolean
  lineCode: string
  lineName: string
}

export function AlertsManagement() {
  const [alerts, setAlerts] = useState<TrafficAlert[]>([])
  const [filteredAlerts, setFilteredAlerts] = useState<TrafficAlert[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [statusFilter, setStatusFilter] = useState("ACTIVE")
  const [newAlert, setNewAlert] = useState({
    lineId: "",
    type: "DELAY" as const,
    description: "",
    delayMinutes: 0,
    expectedEndTime: "",
  })
  const [isDialogOpen, setIsDialogOpen] = useState(false)

  const fetchAlerts = async () => {
    try {
      setLoading(true)
      const response = await fetch("http://localhost:8080/api/alerts", {
        headers: { Accept: "application/json" },
      })
      if (!response.ok) throw new Error("Failed to fetch alerts")
      const data = await response.json()
      setAlerts(Array.isArray(data) ? data : [])
      setError(null)
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchAlerts()
    const interval = setInterval(fetchAlerts, 15000)
    return () => clearInterval(interval)
  }, [])

  useEffect(() => {
    let filtered = alerts
    if (statusFilter === "ACTIVE") {
      filtered = filtered.filter((alert) => alert.isActive)
    } else if (statusFilter === "INACTIVE") {
      filtered = filtered.filter((alert) => !alert.isActive)
    }
    setFilteredAlerts(filtered)
  }, [alerts, statusFilter])

  const handleAddAlert = async () => {
    if (!newAlert.lineId || !newAlert.description) return
    try {
      const response = await fetch(`http://localhost:8080/api/alerts/lines/${newAlert.lineId}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          type: newAlert.type,
          description: newAlert.description,
          delayMinutes: newAlert.delayMinutes,
          expectedEndTime: newAlert.expectedEndTime,
        }),
      })
      if (!response.ok) throw new Error("Failed to create alert")
      await fetchAlerts()
      setNewAlert({ lineId: "", type: "DELAY", description: "", delayMinutes: 0, expectedEndTime: "" })
      setIsDialogOpen(false)
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    }
  }

  const handleDeleteAlert = async (id: number) => {
    try {
      const response = await fetch(`http://localhost:8080/api/alerts/${id}`, {
        method: "DELETE",
      })
      if (!response.ok) throw new Error("Failed to delete alert")
      await fetchAlerts()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    }
  }

  const handleDeactivateAlert = async (id: number) => {
    try {
      const response = await fetch(`http://localhost:8080/api/alerts/${id}/deactivate`, {
        method: "PATCH",
      })
      if (!response.ok) throw new Error("Failed to deactivate alert")
      await fetchAlerts()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    }
  }

  const getAlertColor = (type: string) => {
    switch (type) {
      case "DELAY":
        return "bg-warning/20 text-warning border-warning/30"
      case "ACCIDENT":
        return "bg-destructive/20 text-destructive border-destructive/30"
      case "MAINTENANCE":
        return "bg-info/20 text-info border-info/30"
      default:
        return "bg-muted/20 text-muted-foreground border-muted/30"
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <Spinner className="size-8" />
      </div>
    )
  }

  const activeCount = alerts.filter((a) => a.isActive).length
  const inactiveCount = alerts.filter((a) => !a.isActive).length

  return (
    <div className="space-y-6">
      {error && (
        <Card className="border-destructive/50 bg-destructive/10">
          <CardContent className="pt-6 flex items-center gap-3">
            <AlertCircle className="w-5 h-5 text-destructive" />
            <p className="text-sm text-destructive">{error}</p>
          </CardContent>
        </Card>
      )}

      {/* Stats Cards */}
      <div className="grid gap-4 md:grid-cols-2">
        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm text-muted-foreground">Active Alerts</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="text-3xl font-bold text-warning">{activeCount}</div>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm text-muted-foreground">Resolved Alerts</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="text-3xl font-bold text-success">{inactiveCount}</div>
          </CardContent>
        </Card>
      </div>

      {/* Controls */}
      <Card>
        <CardHeader>
          <CardTitle className="text-lg flex items-center justify-between">
            <span>Traffic Alerts Management</span>
            <div className="flex items-center gap-2">
              <Button variant="outline" size="sm" onClick={fetchAlerts} className="gap-2 bg-transparent">
                <RefreshCw className="w-4 h-4" />
                Refresh
              </Button>
              <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
                <DialogTrigger asChild>
                  <Button size="sm" className="gap-2">
                    <Plus className="w-4 h-4" />
                    New Alert
                  </Button>
                </DialogTrigger>
                <DialogContent>
                  <DialogHeader>
                    <DialogTitle>Create Traffic Alert</DialogTitle>
                  </DialogHeader>
                  <div className="space-y-4">
                    <Input
                      type="number"
                      placeholder="Line ID"
                      value={newAlert.lineId}
                      onChange={(e) => setNewAlert({ ...newAlert, lineId: e.target.value })}
                    />
                    <Select value={newAlert.type} onValueChange={(type) => setNewAlert({ ...newAlert, type })}>
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="DELAY">Delay</SelectItem>
                        <SelectItem value="ACCIDENT">Accident</SelectItem>
                        <SelectItem value="MAINTENANCE">Maintenance</SelectItem>
                      </SelectContent>
                    </Select>
                    <Input
                      placeholder="Description"
                      value={newAlert.description}
                      onChange={(e) => setNewAlert({ ...newAlert, description: e.target.value })}
                    />
                    <Input
                      type="number"
                      placeholder="Delay Minutes"
                      value={newAlert.delayMinutes}
                      onChange={(e) => setNewAlert({ ...newAlert, delayMinutes: Number.parseInt(e.target.value) })}
                    />
                    <Input
                      type="datetime-local"
                      value={newAlert.expectedEndTime}
                      onChange={(e) => setNewAlert({ ...newAlert, expectedEndTime: e.target.value })}
                    />
                    <Button onClick={handleAddAlert} className="w-full">
                      Create Alert
                    </Button>
                  </div>
                </DialogContent>
              </Dialog>
            </div>
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Select value={statusFilter} onValueChange={setStatusFilter}>
            <SelectTrigger className="w-full sm:w-48">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All Alerts</SelectItem>
              <SelectItem value="ACTIVE">Active Only</SelectItem>
              <SelectItem value="INACTIVE">Resolved Only</SelectItem>
            </SelectContent>
          </Select>
        </CardContent>
      </Card>

      {/* Alerts List */}
      <div className="grid gap-4">
        {filteredAlerts.map((alert) => (
          <Card
            key={alert.id}
            className="hover:shadow-lg transition-shadow border-l-4"
            style={{
              borderLeftColor: alert.type === "DELAY" ? "#f59e0b" : alert.type === "ACCIDENT" ? "#ef4444" : "#3b82f6",
            }}
          >
            <CardHeader className="pb-3">
              <div className="flex items-start justify-between gap-2">
                <div className="flex-1">
                  <div className="flex items-center gap-2">
                    <CardTitle className="text-lg">{alert.lineName}</CardTitle>
                    <Badge className={getAlertColor(alert.type)}>{alert.type}</Badge>
                    <Badge variant={alert.isActive ? "default" : "outline"}>
                      {alert.isActive ? "Active" : "Resolved"}
                    </Badge>
                  </div>
                  <p className="text-sm text-muted-foreground mt-1">{alert.description}</p>
                </div>
              </div>
            </CardHeader>
            <CardContent className="space-y-3">
              <div className="grid grid-cols-2 gap-4 text-sm">
                <div className="flex justify-between">
                  <span className="text-muted-foreground">Delay:</span>
                  <span className="font-medium">{alert.delayMinutes} min</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-muted-foreground">Line Code:</span>
                  <span className="font-medium">{alert.lineCode}</span>
                </div>
              </div>
              <div className="text-xs text-muted-foreground space-y-1">
                <div className="flex items-center gap-2">
                  <Clock className="w-3 h-3" />
                  Start: {new Date(alert.startTime).toLocaleString()}
                </div>
                <div className="flex items-center gap-2">
                  <Clock className="w-3 h-3" />
                  Expected End: {new Date(alert.expectedEndTime).toLocaleString()}
                </div>
              </div>
              <div className="flex gap-2 pt-2">
                {alert.isActive && (
                  <Button
                    variant="outline"
                    size="sm"
                    onClick={() => handleDeactivateAlert(alert.id)}
                    className="flex-1"
                  >
                    Mark Resolved
                  </Button>
                )}
                <Button variant="destructive" size="sm" onClick={() => handleDeleteAlert(alert.id)} className="gap-2">
                  <Trash2 className="w-4 h-4" />
                  Delete
                </Button>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      {filteredAlerts.length === 0 && (
        <Card className="bg-muted/30">
          <CardContent className="py-12 text-center">
            <p className="text-muted-foreground">
              {statusFilter === "ACTIVE" ? "No active alerts" : "No alerts found"}
            </p>
          </CardContent>
        </Card>
      )}
    </div>
  )
}
