import { useState, useEffect, useCallback } from 'react'
import GraphCanvas from './components/GraphCanvas'
import Sidebar from './components/Sidebar'
import './App.css'

const LEGEND = [
  { type: 'Character', color: '#9b2335', label: 'Character' },
  { type: 'Legion',    color: '#b8860b', label: 'Legion' },
  { type: 'Event',     color: '#6a0dad', label: 'Event' },
  { type: 'Planet',    color: '#1a6b8a', label: 'Planet' },
  { type: 'Faction',   color: '#1d6e3a', label: 'Faction' },
]

export default function App() {
  const [graphData, setGraphData]       = useState(null)
  const [selectedNode, setSelectedNode] = useState(null)
  const [connections, setConnections]   = useState([])
  const [searchQuery, setSearchQuery]   = useState('')
  const [loading, setLoading]           = useState(true)
  const [error, setError]               = useState(null)

  useEffect(() => {
    fetch('/api/graph')
      .then((r) => {
        if (!r.ok) throw new Error(`HTTP ${r.status}`)
        return r.json()
      })
      .then((data) => {
        setGraphData(data)
        setLoading(false)
      })
      .catch((e) => {
        setError(e.message)
        setLoading(false)
      })
  }, [])

  const handleNodeSelect = useCallback((nodeData) => {
    setSelectedNode(nodeData)
    setConnections([])

    if (!nodeData) return

    const endpoint =
      nodeData.nodeType === 'Character'
        ? `/api/characters/${encodeURIComponent(nodeData.label)}`
        : nodeData.nodeType === 'Event'
        ? `/api/events/${encodeURIComponent(nodeData.label)}`
        : null

    if (!endpoint) return

    fetch(endpoint)
      .then((r) => r.json())
      .then((data) => setConnections(data.connections ?? []))
      .catch(() => {})
  }, [])

  return (
    <div className="app">
      <header className="header">
        <div className="header-brand">
          <span className="header-sigil">⚔</span>
          <h1>Grimoire <span className="header-40k">40k</span></h1>
          <span className="header-sub">Horus Heresy Knowledge Graph</span>
        </div>

        <div className="search-wrap">
          <input
            type="search"
            className="search-input"
            placeholder="Search characters, legions, events, planets…"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </div>

        <div className="legend">
          {LEGEND.map((l) => (
            <div key={l.type} className="legend-item">
              <span className="legend-dot" style={{ background: l.color }} />
              {l.label}
            </div>
          ))}
        </div>
      </header>

      <main className="main">
        {loading && (
          <div className="loading">
            <div className="loading-spinner" />
            <p>Loading the Horus Heresy…</p>
          </div>
        )}
        {error && (
          <div className="error">
            <p>Failed to load graph: {error}</p>
            <p>Make sure the backend is running on port 8080.</p>
          </div>
        )}
        {!loading && !error && graphData && (
          <GraphCanvas
            data={graphData}
            searchQuery={searchQuery}
            onNodeSelect={handleNodeSelect}
          />
        )}

        {selectedNode && (
          <Sidebar
            node={selectedNode}
            connections={connections}
            onClose={() => { setSelectedNode(null); setConnections([]) }}
          />
        )}
      </main>

      {graphData && !loading && (
        <footer className="footer">
          {graphData.nodes?.length ?? 0} nodes · {graphData.edges?.length ?? 0} relationships
        </footer>
      )}
    </div>
  )
}
