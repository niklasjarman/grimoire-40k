import { useState } from 'react'

const STATUS_CLASS = {
  loyalist: 'status-loyalist',
  traitor:  'status-traitor',
  unknown:  'status-unknown',
}

const TYPE_LABELS = {
  Character: 'Character',
  Legion:    'Space Marine Legion',
  Event:     'Historical Event',
  Planet:    'Planet / World',
  Faction:   'Faction',
}

export default function Sidebar({ node, connections, onClose }) {
  const [imgError, setImgError] = useState(false)

  if (!node) return null

  const typeLabel = TYPE_LABELS[node.nodeType] ?? node.nodeType
  const isLegion  = node.nodeType === 'Legion'

  const groupedConnections = connections?.reduce((acc, c) => {
    const key = c.relType
    if (!acc[key]) acc[key] = []
    acc[key].push(c)
    return acc
  }, {})

  return (
    <aside className="sidebar">
      <button className="sidebar-close" onClick={onClose} aria-label="Close">✕</button>

      {node.imageUrl && !imgError && (
        <div className={`sidebar-image-wrap ${isLegion ? 'sidebar-image-badge' : ''}`}>
          <img
            src={node.imageUrl}
            alt={node.label ?? node.name}
            className="sidebar-image"
            onError={() => setImgError(true)}
          />
        </div>
      )}

      <div className="sidebar-type-badge">{typeLabel}</div>
      <h2 className="sidebar-title">{node.label ?? node.name}</h2>
      {node.title && <p className="sidebar-subtitle">{node.title}</p>}

      {node.status && (
        <span className={`sidebar-status ${STATUS_CLASS[node.status] ?? ''}`}>
          {node.status.toUpperCase()}
        </span>
      )}

      {node.description && (
        <p className="sidebar-description">{node.description}</p>
      )}

      <div className="sidebar-meta">
        {node.allegiance  && <p><span>Allegiance</span>{node.allegiance}</p>}
        {node.number !== undefined && <p><span>Legion No.</span>{node.number}</p>}
        {node.dateInLore  && <p><span>Date</span>{node.dateInLore}</p>}
        {node.outcome     && <p><span>Outcome</span>{node.outcome}</p>}
        {node.system      && <p><span>System</span>{node.system}</p>}
        {node.significance && <p><span>Significance</span>{node.significance}</p>}
        {node.side        && <p><span>Side</span>{node.side}</p>}
      </div>

      {groupedConnections && Object.keys(groupedConnections).length > 0 && (
        <div className="sidebar-connections">
          <h3>Connections</h3>
          {Object.entries(groupedConnections).map(([relType, items]) => (
            <div key={relType} className="connection-group">
              <div className="connection-rel-type">{relType.replace(/_/g, ' ')}</div>
              <ul>
                {items.map((c, i) => (
                  <li key={i} className={`conn-${c.nodeType?.toLowerCase()}`}>
                    {c.nodeName}
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>
      )}
    </aside>
  )
}
