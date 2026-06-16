# Grimoire 40k

An interactive knowledge graph explorer for Warhammer 40,000 lore, starting with the Horus Heresy.

Search and visually explore the characters, legions, events, and planets that define the most pivotal moment in 40k history — with relationship types like BETRAYED, FOUGHT_IN, and COMMANDS rendered as a navigable graph.

## Stack

- **Backend:** Java Spring Boot + Spring Data Neo4j
- **Database:** Neo4j Aura
- **Frontend:** React + Cytoscape.js
- **Deployment:** Railway

## Features (Phase 1)

- All 18 Space Marine Legions with primarchs and allegiances
- Major Horus Heresy events, battles, and planets
- Interactive graph explorer — click any node to see its connections
- Search by character, legion, event, or planet
- REST API with full graph endpoint for frontend consumption

## Running Locally

### Prerequisites

- Java 21+
- Node.js 18+
- A Neo4j Aura Free instance ([console.neo4j.io](https://console.neo4j.io))

### 1. Configure the database

Copy the example properties file and fill in your credentials:

```bash
cp backend/src/main/resources/application.properties.example \
   backend/src/main/resources/application.properties
```

Edit `application.properties`:

```properties
spring.neo4j.uri=neo4j+s://<your-instance-id>.databases.neo4j.io
spring.neo4j.authentication.username=<your-username>
spring.neo4j.authentication.password=<your-password>
spring.data.neo4j.database=neo4j
```

### 2. Start the backend

```bash
cd backend
./gradlew bootRun
```

The server starts on **http://localhost:8080**. On first run it seeds the full
Horus Heresy knowledge graph into Neo4j — 18 legions, 19 primarchs, 10 major
events, 15 planets, and all relationship types. Seeding is idempotent and skips
if data already exists.

### 3. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173** in your browser.

The Vite dev server proxies `/api` requests to the Spring Boot backend, so no
CORS configuration is needed during development.

### REST API

| Endpoint | Description |
|---|---|
| `GET /api/characters` | All characters, ordered by name |
| `GET /api/characters/{name}` | Character + all relationship connections |
| `GET /api/legions` | All 18 legions ordered by number |
| `GET /api/events` | All events ordered by in-lore date |
| `GET /api/events/{name}` | Event + all relationship connections |
| `GET /api/graph` | Full graph as `{ nodes, edges }` for Cytoscape |

### Graph node types

| Shape | Color | Type |
|---|---|---|
| Circle | Red | Character |
| Diamond | Gold | Legion |
| Rectangle | Purple | Event |
| Hexagon | Teal | Planet |
| Triangle | Green | Faction |