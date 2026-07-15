import { useEffect, useRef, useCallback, useState } from 'react'
import cytoscape from 'cytoscape'

const NODE_COLORS = {
  Character: '#9b2335',
  Legion:    '#b8860b',
  Event:     '#6a0dad',
  Planet:    '#1a6b8a',
  Faction:   '#1d6e3a',
}

const NODE_SHAPES = {
  Character: 'ellipse',
  Legion:    'diamond',
  Event:     'rectangle',
  Planet:    'hexagon',
  Faction:   'triangle',
}

const getCytoscapeStyles = () => [
  {
    selector: 'node',
    style: {
      'background-color': (ele) => NODE_COLORS[ele.data('nodeType')] ?? '#555',
      'shape': (ele) => NODE_SHAPES[ele.data('nodeType')] ?? 'ellipse',
      'label': 'data(label)',
      'color': '#e8d5b7',
      'font-size': '10px',
      'font-family': '"Crimson Text", Georgia, serif',
      'text-valign': 'center',
      'text-halign': 'center',
      'text-wrap': 'wrap',
      'text-max-width': '70px',
      'width': '55px',
      'height': '55px',
      'border-color': '#4a3728',
      'border-width': '2px',
      'text-outline-color': '#1a1008',
      'text-outline-width': '2px',
    },
  },
  {
    selector: 'node.highlighted',
    style: {
      'border-color': '#e8d5b7',
      'border-width': '3px',
      'width': '65px',
      'height': '65px',
    },
  },
  {
    selector: 'node.dimmed',
    style: {
      'opacity': 0.2,
    },
  },
  {
    selector: 'node.selected',
    style: {
      'border-color': '#ffcc44',
      'border-width': '4px',
      'width': '70px',
      'height': '70px',
    },
  },
  {
    selector: 'edge',
    style: {
      'width': 1.5,
      'line-color': '#3a2e22',
      'target-arrow-color': '#5a4a38',
      'target-arrow-shape': 'triangle',
      'curve-style': 'bezier',
      'label': 'data(label)',
      'font-size': '8px',
      'font-family': 'monospace',
      'color': '#8a7060',
      'text-rotation': 'autorotate',
      'text-outline-color': '#1a1008',
      'text-outline-width': '1px',
      'text-background-opacity': 0,
    },
  },
  {
    selector: 'edge.dimmed',
    style: {
      'opacity': 0.05,
    },
  },
  {
    selector: 'edge.highlighted',
    style: {
      'line-color': '#8a6040',
      'target-arrow-color': '#8a6040',
      'width': 2.5,
    },
  },
]

function normalizeAllegiance(raw) {
  if (!raw) return null
  return raw === 'chaos' ? 'traitor' : raw
}

export default function GraphCanvas({ data, searchQuery, activeTypes, allegianceFilter, onNodeSelect }) {
  const containerRef = useRef(null)
  const cyRef        = useRef(null)
  const [tooltip, setTooltip] = useState({ visible: false, x: 0, y: 0, label: '', type: '' })

  const buildElements = useCallback((data) => {
    const nodes = data.nodes.map((n) => ({
      data: {
        id: n.id,
        label: n.props.name ?? n.id,
        nodeType: n.type,
        ...n.props,
      },
    }))

    const edges = data.edges.map((e) => ({
      data: {
        id: e.id,
        source: e.source,
        target: e.target,
        label: e.type.replace(/_/g, ' '),
      },
    }))

    return [...nodes, ...edges]
  }, [])

  useEffect(() => {
    if (!data || !containerRef.current) return

    if (cyRef.current) cyRef.current.destroy()

    cyRef.current = cytoscape({
      container: containerRef.current,
      elements: buildElements(data),
      style: getCytoscapeStyles(),
      layout: {
        name: 'cose',
        animate: false,
        randomize: false,
        nodeRepulsion: () => 12000,
        idealEdgeLength: () => 120,
        edgeElasticity: () => 32,
        numIter: 2000,
        padding: 40,
      },
      minZoom: 0.1,
      maxZoom: 4,
    })

    cyRef.current.on('tap', 'node', (evt) => {
      const node = evt.target
      cyRef.current.elements().removeClass('selected')
      node.addClass('selected')
      onNodeSelect(node.data())
    })

    cyRef.current.on('tap', (evt) => {
      if (evt.target === cyRef.current) {
        cyRef.current.elements().removeClass('selected')
        onNodeSelect(null)
      }
    })

    cyRef.current.on('mouseover', 'node', (evt) => {
      const node = evt.target
      const { x, y } = evt.renderedPosition
      setTooltip({
        visible: true,
        x: x + 12,
        y: y - 40,
        label: node.data('label'),
        type: node.data('nodeType'),
      })
    })

    cyRef.current.on('mouseout', 'node', () => {
      setTooltip(t => ({ ...t, visible: false }))
    })

    return () => {
      if (cyRef.current) cyRef.current.destroy()
    }
  }, [data, buildElements, onNodeSelect])

  // Apply type + allegiance filters
  useEffect(() => {
    const cy = cyRef.current
    if (!cy) return

    cy.nodes().forEach(node => {
      const type = node.data('nodeType')

      if (!activeTypes.has(type)) {
        node.hide()
        return
      }

      if (allegianceFilter !== 'all' && ['Character', 'Legion', 'Faction'].includes(type)) {
        const raw = node.data('status') ?? node.data('allegiance') ?? node.data('side')
        if (normalizeAllegiance(raw) !== allegianceFilter) {
          node.hide()
          return
        }
      }

      node.show()
    })

    cy.edges().forEach(edge => {
      if (edge.source().hidden() || edge.target().hidden()) {
        edge.hide()
      } else {
        edge.show()
      }
    })
  }, [activeTypes, allegianceFilter])

  // Search highlighting (operates on visible nodes only)
  useEffect(() => {
    const cy = cyRef.current
    if (!cy) return

    if (!searchQuery || searchQuery.trim() === '') {
      cy.elements().removeClass('highlighted dimmed')
      return
    }

    const q = searchQuery.toLowerCase()
    const matching = cy.nodes().filter((n) =>
      !n.hidden() && (n.data('label') ?? '').toLowerCase().includes(q)
    )

    if (matching.length === 0) {
      cy.elements().removeClass('highlighted dimmed')
      return
    }

    const neighborhood = matching.closedNeighborhood()
    cy.elements().addClass('dimmed').removeClass('highlighted')
    neighborhood.removeClass('dimmed').addClass('highlighted')
  }, [searchQuery])

  return (
    <div style={{ position: 'relative', width: '100%', height: '100%' }}>
      <div ref={containerRef} className="graph-canvas" />
      {tooltip.visible && (
        <div
          className="node-tooltip"
          style={{ left: tooltip.x, top: tooltip.y }}
        >
          <strong>{tooltip.label}</strong>
          <span className="tooltip-type">{tooltip.type}</span>
        </div>
      )}
    </div>
  )
}
