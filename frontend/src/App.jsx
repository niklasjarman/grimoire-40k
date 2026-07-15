import { useState, useEffect, useCallback, useMemo } from 'react'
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

const ALL_TYPES = new Set(LEGEND.map(l => l.type))
const ALLEGIANCES = ['all', 'loyalist', 'traitor', 'unknown']

export default function App() {
  const [graphData, setGraphData]           = useState(null)
  const [selectedNode, setSelectedNode]     = useState(null)
  const [connections, setConnections]       = useState([])
  const [searchQuery, setSearchQuery]       = useState('')
  const [loading, setLoading]               = useState(true)
  const [error, setError]                   = useState(null)
  const [activeTypes, setActiveTypes]       = useState(new Set(ALL_TYPES))
  const [allegianceFilter, setAllegiance]   = useState('all')

  useEffect(() => {
    fetch('/api/graph')
      .then((r) => {
        if (!r.ok) throw new Error(`HTTP ${r.status}`)
        return r.json()
      })
      .then((data) => { setGraphData(data); setLoading(false) })
      .catch((e)   => { setError(e.message); setLoading(false) })
  }, [])

  const toggleType = useCallback((type) => {
    setActiveTypes(prev => {
      const next = new Set(prev)
      next.has(type) ? next.delete(type) : next.add(type)
      return next
    })
  }, [])

  const handleNodeSelect = useCallback((nodeData) => {
    setSelectedNode(nodeData)
    setConnections([])
    if (!nodeData) return

    const ENDPOINTS = {
      Character: `/api/characters/${encodeURIComponent(nodeData.label)}`,
      Event:     `/api/events/${encodeURIComponent(nodeData.label)}`,
      Faction:   `/api/factions/${encodeURIComponent(nodeData.label)}`,
      Planet:    `/api/planets/${encodeURIComponent(nodeData.label)}`,
    }
    const endpoint = ENDPOINTS[nodeData.nodeType]
    if (!endpoint) return

    fetch(endpoint)
      .then((r) => r.json())
      .then((data) => setConnections(data.connections ?? []))
      .catch(() => {})
  }, [])

  const visibleCount = useMemo(() => {
    if (!graphData) return 0
    return graphData.nodes.filter(n => {
      if (!activeTypes.has(n.type)) return false
      if (allegianceFilter === 'all') return true
      if (!['Character', 'Legion', 'Faction'].includes(n.type)) return true
      const a = n.props.status ?? n.props.allegiance ?? n.props.side ?? ''
      return (a === 'chaos' ? 'traitor' : a) === allegianceFilter
    }).length
  }, [graphData, activeTypes, allegianceFilter])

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

        <div className="header-filters">
          <div className="legend">
            {LEGEND.map((l) => (
              <button
                key={l.type}
                className={`legend-item ${activeTypes.has(l.type) ? 'active' : 'inactive'}`}
                onClick={() => toggleType(l.type)}
                title={`Toggle ${l.label} nodes`}
              >
                <span className="legend-dot" style={{ background: l.color }} />
                {l.label}
              </button>
            ))}
          </div>

          <div className="allegiance-filter">
            {ALLEGIANCES.map(a => (
              <button
                key={a}
                className={`allegiance-btn allegiance-${a} ${allegianceFilter === a ? 'active' : ''}`}
                onClick={() => setAllegiance(a)}
              >
                {a === 'all' ? 'All' : a.charAt(0).toUpperCase() + a.slice(1)}
              </button>
            ))}
          </div>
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
            activeTypes={activeTypes}
            allegianceFilter={allegianceFilter}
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
          {visibleCount} / {graphData.nodes?.length ?? 0} nodes · {graphData.edges?.length ?? 0} relationships
        </footer>
      )}
    </div>
  )
}
