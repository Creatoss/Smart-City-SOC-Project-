"use client"

import { useState, useEffect } from "react"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Spinner } from "@/components/ui/spinner"
import { AlertCircle, Plus, RefreshCw, Trash2, MapPin } from "lucide-react"
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog"

interface Stop {
  id: number
  code: string
  name: string
  latitude: number
  longitude: number
  address: string
  city: string
}

export function StopsManagement() {
  const [stops, setStops] = useState<Stop[]>([])
  const [filteredStops, setFilteredStops] = useState<Stop[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [searchName, setSearchName] = useState("")
  const [newStop, setNewStop] = useState({
    code: "",
    name: "",
    latitude: 0,
    longitude: 0,
    address: "",
    city: "",
  })
  const [isDialogOpen, setIsDialogOpen] = useState(false)

  const fetchStops = async () => {
    try {
      setLoading(true)
      const response = await fetch("http://localhost:8080/api/stops", {
        headers: { Accept: "application/json" },
      })
      if (!response.ok) throw new Error("Failed to fetch stops")
      const data = await response.json()
      setStops(Array.isArray(data) ? data : [])
      setError(null)
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchStops()
  }, [])

  useEffect(() => {
    let filtered = stops
    if (searchName) {
      filtered = filtered.filter(
        (stop) =>
          stop.name.toLowerCase().includes(searchName.toLowerCase()) ||
          stop.code.toLowerCase().includes(searchName.toLowerCase()),
      )
    }
    setFilteredStops(filtered)
  }, [stops, searchName])

  const handleAddStop = async () => {
    if (!newStop.code || !newStop.name) return
    try {
      const response = await fetch("http://localhost:8080/api/stops", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(newStop),
      })
      if (!response.ok) throw new Error("Failed to create stop")
      await fetchStops()
      setNewStop({ code: "", name: "", latitude: 0, longitude: 0, address: "", city: "" })
      setIsDialogOpen(false)
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    }
  }

  const handleDeleteStop = async (id: number) => {
    try {
      const response = await fetch(`http://localhost:8080/api/stops/${id}`, {
        method: "DELETE",
      })
      if (!response.ok) throw new Error("Failed to delete stop")
      await fetchStops()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <Spinner className="size-8" />
      </div>
    )
  }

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

      {/* Controls */}
      <Card>
        <CardHeader>
          <CardTitle className="text-lg flex items-center justify-between">
            <span>Transport Stops Management</span>
            <div className="flex items-center gap-2">
              <Button variant="outline" size="sm" onClick={fetchStops} className="gap-2 bg-transparent">
                <RefreshCw className="w-4 h-4" />
                Refresh
              </Button>
              <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
                <DialogTrigger asChild>
                  <Button size="sm" className="gap-2">
                    <Plus className="w-4 h-4" />
                    New Stop
                  </Button>
                </DialogTrigger>
                <DialogContent>
                  <DialogHeader>
                    <DialogTitle>Create New Transport Stop</DialogTitle>
                  </DialogHeader>
                  <div className="space-y-4">
                    <Input
                      placeholder="Stop Code (e.g., STOP-001)"
                      value={newStop.code}
                      onChange={(e) => setNewStop({ ...newStop, code: e.target.value })}
                    />
                    <Input
                      placeholder="Stop Name"
                      value={newStop.name}
                      onChange={(e) => setNewStop({ ...newStop, name: e.target.value })}
                    />
                    <Input
                      placeholder="Address"
                      value={newStop.address}
                      onChange={(e) => setNewStop({ ...newStop, address: e.target.value })}
                    />
                    <Input
                      placeholder="City"
                      value={newStop.city}
                      onChange={(e) => setNewStop({ ...newStop, city: e.target.value })}
                    />
                    <Input
                      type="number"
                      placeholder="Latitude"
                      step="0.0001"
                      value={newStop.latitude}
                      onChange={(e) => setNewStop({ ...newStop, latitude: Number.parseFloat(e.target.value) })}
                    />
                    <Input
                      type="number"
                      placeholder="Longitude"
                      step="0.0001"
                      value={newStop.longitude}
                      onChange={(e) => setNewStop({ ...newStop, longitude: Number.parseFloat(e.target.value) })}
                    />
                    <Button onClick={handleAddStop} className="w-full">
                      Create Stop
                    </Button>
                  </div>
                </DialogContent>
              </Dialog>
            </div>
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Input
            placeholder="Search by name or code..."
            value={searchName}
            onChange={(e) => setSearchName(e.target.value)}
          />
        </CardContent>
      </Card>

      {/* Stops Grid */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
        {filteredStops.map((stop) => (
          <Card key={stop.id} className="hover:shadow-lg transition-shadow">
            <CardHeader className="pb-3">
              <CardTitle className="text-lg flex items-start gap-2">
                <MapPin className="w-5 h-5 text-primary mt-0.5 flex-shrink-0" />
                <div>
                  <p>{stop.name}</p>
                  <p className="text-sm text-muted-foreground font-normal">{stop.code}</p>
                </div>
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-3">
              <div className="text-sm space-y-2">
                <div className="flex justify-between">
                  <span className="text-muted-foreground">Address:</span>
                  <span className="font-medium">{stop.address}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-muted-foreground">City:</span>
                  <span className="font-medium">{stop.city}</span>
                </div>
                <div className="text-xs text-muted-foreground pt-2">
                  📍 {stop.latitude.toFixed(4)}, {stop.longitude.toFixed(4)}
                </div>
              </div>
              <Button
                variant="destructive"
                size="sm"
                onClick={() => handleDeleteStop(stop.id)}
                className="w-full gap-2 mt-2"
              >
                <Trash2 className="w-4 h-4" />
                Delete
              </Button>
            </CardContent>
          </Card>
        ))}
      </div>

      {filteredStops.length === 0 && (
        <Card className="bg-muted/30">
          <CardContent className="py-12 text-center">
            <p className="text-muted-foreground">No transport stops found</p>
          </CardContent>
        </Card>
      )}
    </div>
  )
}
