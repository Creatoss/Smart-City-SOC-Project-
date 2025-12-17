"use client"

import { useState, useEffect } from "react"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Badge } from "@/components/ui/badge"
import { Spinner } from "@/components/ui/spinner"
import { AlertCircle, Plus, RefreshCw, Trash2 } from "lucide-react"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog"

interface Line {
  id: number
  code: string
  name: string
  type: "BUS" | "METRO" | "TRAIN" | "TRAM"
  status: "NORMAL" | "DELAYED" | "CANCELLED"
  operator: string
  color: string
  createdAt: string
  updatedAt?: string
}

export function LinesManagement() {
  const [lines, setLines] = useState<Line[]>([])
  const [filteredLines, setFilteredLines] = useState<Line[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [searchCode, setSearchCode] = useState("")
  const [typeFilter, setTypeFilter] = useState<string>("ALL")
  const [newLine, setNewLine] = useState({ code: "", name: "", type: "BUS", operator: "", color: "#005CA9" })
  const [isDialogOpen, setIsDialogOpen] = useState(false)

  const fetchLines = async () => {
    try {
      setLoading(true)
      const response = await fetch("http://localhost:8080/api/lines", {
        headers: { Accept: "application/json" },
      })
      if (!response.ok) throw new Error("Failed to fetch lines")
      const data = await response.json()
      setLines(Array.isArray(data) ? data : [])
      setError(null)
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchLines()
  }, [])

  useEffect(() => {
    let filtered = lines
    if (typeFilter !== "ALL") {
      filtered = filtered.filter((line) => line.type === typeFilter)
    }
    if (searchCode) {
      filtered = filtered.filter(
        (line) =>
          line.code.toLowerCase().includes(searchCode.toLowerCase()) ||
          line.name.toLowerCase().includes(searchCode.toLowerCase()),
      )
    }
    setFilteredLines(filtered)
  }, [lines, typeFilter, searchCode])

  const handleAddLine = async () => {
    if (!newLine.code || !newLine.name) return
    try {
      const response = await fetch("http://localhost:8080/api/lines", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(newLine),
      })
      if (!response.ok) throw new Error("Failed to create line")
      await fetchLines()
      setNewLine({ code: "", name: "", type: "BUS", operator: "", color: "#005CA9" })
      setIsDialogOpen(false)
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    }
  }

  const handleDeleteLine = async (id: number) => {
    try {
      const response = await fetch(`http://localhost:8080/api/lines/${id}`, {
        method: "DELETE",
      })
      if (!response.ok) throw new Error("Failed to delete line")
      await fetchLines()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unknown error")
    }
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case "NORMAL":
        return "bg-success/20 text-success border-success/30"
      case "DELAYED":
        return "bg-warning/20 text-warning border-warning/30"
      case "CANCELLED":
        return "bg-destructive/20 text-destructive border-destructive/30"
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
            <span>Transport Lines Management</span>
            <div className="flex items-center gap-2">
              <Button variant="outline" size="sm" onClick={fetchLines} className="gap-2 bg-transparent">
                <RefreshCw className="w-4 h-4" />
                Refresh
              </Button>
              <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
                <DialogTrigger asChild>
                  <Button size="sm" className="gap-2">
                    <Plus className="w-4 h-4" />
                    New Line
                  </Button>
                </DialogTrigger>
                <DialogContent>
                  <DialogHeader>
                    <DialogTitle>Create New Transport Line</DialogTitle>
                  </DialogHeader>
                  <div className="space-y-4">
                    <Input
                      placeholder="Line Code (e.g., BUS-42)"
                      value={newLine.code}
                      onChange={(e) => setNewLine({ ...newLine, code: e.target.value })}
                    />
                    <Input
                      placeholder="Line Name"
                      value={newLine.name}
                      onChange={(e) => setNewLine({ ...newLine, name: e.target.value })}
                    />
                    <Select value={newLine.type} onValueChange={(type) => setNewLine({ ...newLine, type })}>
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="BUS">Bus</SelectItem>
                        <SelectItem value="METRO">Metro</SelectItem>
                        <SelectItem value="TRAIN">Train</SelectItem>
                        <SelectItem value="TRAM">Tram</SelectItem>
                      </SelectContent>
                    </Select>
                    <Input
                      placeholder="Operator"
                      value={newLine.operator}
                      onChange={(e) => setNewLine({ ...newLine, operator: e.target.value })}
                    />
                    <div className="flex items-center gap-3">
                      <Input
                        type="color"
                        value={newLine.color}
                        onChange={(e) => setNewLine({ ...newLine, color: e.target.value })}
                        className="w-20 h-10"
                      />
                      <span className="text-sm text-muted-foreground">Line Color</span>
                    </div>
                    <Button onClick={handleAddLine} className="w-full">
                      Create Line
                    </Button>
                  </div>
                </DialogContent>
              </Dialog>
            </div>
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="flex gap-2 flex-col sm:flex-row">
            <Input
              placeholder="Search by code or name..."
              value={searchCode}
              onChange={(e) => setSearchCode(e.target.value)}
              className="flex-1"
            />
            <Select value={typeFilter} onValueChange={setTypeFilter}>
              <SelectTrigger className="w-full sm:w-40">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">All Types</SelectItem>
                <SelectItem value="BUS">Bus</SelectItem>
                <SelectItem value="METRO">Metro</SelectItem>
                <SelectItem value="TRAIN">Train</SelectItem>
                <SelectItem value="TRAM">Tram</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </CardContent>
      </Card>

      {/* Lines Grid */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
        {filteredLines.map((line) => (
          <Card key={line.id} className="hover:shadow-lg transition-shadow">
            <CardHeader className="pb-3">
              <div className="flex items-start justify-between gap-2">
                <div className="flex-1">
                  <CardTitle className="text-lg">{line.code}</CardTitle>
                  <p className="text-sm text-muted-foreground mt-1">{line.name}</p>
                </div>
                <div className="w-6 h-6 rounded border" style={{ backgroundColor: line.color }} />
              </div>
            </CardHeader>
            <CardContent className="space-y-3">
              <div className="flex items-center justify-between text-sm">
                <span className="text-muted-foreground">Type:</span>
                <Badge variant="outline">{line.type}</Badge>
              </div>
              <div className="flex items-center justify-between text-sm">
                <span className="text-muted-foreground">Status:</span>
                <Badge className={getStatusColor(line.status)}>{line.status}</Badge>
              </div>
              <div className="flex items-center justify-between text-sm">
                <span className="text-muted-foreground">Operator:</span>
                <span className="font-medium">{line.operator}</span>
              </div>
              <Button
                variant="destructive"
                size="sm"
                onClick={() => handleDeleteLine(line.id)}
                className="w-full gap-2 mt-2"
              >
                <Trash2 className="w-4 h-4" />
                Delete
              </Button>
            </CardContent>
          </Card>
        ))}
      </div>

      {filteredLines.length === 0 && (
        <Card className="bg-muted/30">
          <CardContent className="py-12 text-center">
            <p className="text-muted-foreground">No transport lines found</p>
          </CardContent>
        </Card>
      )}
    </div>
  )
}
