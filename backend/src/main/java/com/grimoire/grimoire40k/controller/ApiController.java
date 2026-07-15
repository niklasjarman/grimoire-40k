package com.grimoire.grimoire40k.controller;

import com.grimoire.grimoire40k.model.CharacterNode;
import com.grimoire.grimoire40k.model.EventNode;
import com.grimoire.grimoire40k.model.FactionNode;
import com.grimoire.grimoire40k.model.LegionNode;
import com.grimoire.grimoire40k.model.PlanetNode;
import com.grimoire.grimoire40k.repository.CharacterRepository;
import com.grimoire.grimoire40k.repository.EventRepository;
import com.grimoire.grimoire40k.repository.FactionRepository;
import com.grimoire.grimoire40k.repository.LegionRepository;
import com.grimoire.grimoire40k.repository.PlanetRepository;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.SessionConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final CharacterRepository characterRepo;
    private final LegionRepository legionRepo;
    private final EventRepository eventRepo;
    private final FactionRepository factionRepo;
    private final PlanetRepository planetRepo;
    private final Driver driver;

    @Value("${spring.data.neo4j.database:neo4j}")
    private String database;

    @Autowired
    public ApiController(CharacterRepository characterRepo,
                         LegionRepository legionRepo,
                         EventRepository eventRepo,
                         FactionRepository factionRepo,
                         PlanetRepository planetRepo,
                         Driver driver) {
        this.characterRepo = characterRepo;
        this.legionRepo = legionRepo;
        this.eventRepo = eventRepo;
        this.factionRepo = factionRepo;
        this.planetRepo = planetRepo;
        this.driver = driver;
    }

    @GetMapping("/characters")
    public List<CharacterNode> getCharacters() {
        return characterRepo.findAllOrderedByName();
    }

    @GetMapping("/characters/{name}")
    public ResponseEntity<Map<String, Object>> getCharacter(@PathVariable String name) {
        Optional<CharacterNode> found = characterRepo.findById(name);
        if (found.isEmpty()) return ResponseEntity.notFound().build();

        List<Map<String, Object>> connections = queryConnections(name, "Character");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("character", found.get());
        result.put("connections", connections);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/legions")
    public List<LegionNode> getLegions() {
        return legionRepo.findAllOrderedByNumber();
    }

    @GetMapping("/events")
    public List<EventNode> getEvents() {
        return eventRepo.findAllOrderedByDate();
    }

    @GetMapping("/events/{name}")
    public ResponseEntity<Map<String, Object>> getEvent(@PathVariable String name) {
        Optional<EventNode> found = eventRepo.findById(name);
        if (found.isEmpty()) return ResponseEntity.notFound().build();

        List<Map<String, Object>> connections = queryConnections(name, "Event");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("event", found.get());
        result.put("connections", connections);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/factions/{name}")
    public ResponseEntity<Map<String, Object>> getFaction(@PathVariable String name) {
        Optional<FactionNode> found = factionRepo.findById(name);
        if (found.isEmpty()) return ResponseEntity.notFound().build();

        List<Map<String, Object>> connections = queryConnections(name, "Faction");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("faction", found.get());
        result.put("connections", connections);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/planets/{name}")
    public ResponseEntity<Map<String, Object>> getPlanet(@PathVariable String name) {
        Optional<PlanetNode> found = planetRepo.findById(name);
        if (found.isEmpty()) return ResponseEntity.notFound().build();

        List<Map<String, Object>> connections = queryConnections(name, "Planet");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("planet", found.get());
        result.put("connections", connections);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search")
    public List<Map<String, Object>> search(@RequestParam String q) {
        try (Session session = driver.session(SessionConfig.forDatabase(database))) {
            var records = session.run(
                "MATCH (n) WHERE (n:Character OR n:Legion OR n:Event OR n:Planet OR n:Faction) " +
                "AND toLower(n.name) CONTAINS toLower($q) " +
                "RETURN labels(n)[0] AS type, n.name AS name, properties(n) AS props " +
                "ORDER BY n.name LIMIT 20",
                Map.of("q", q)
            );
            return records.stream().map(r -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("type", r.get("type").asString());
                item.put("name", r.get("name").asString());
                item.put("props", r.get("props").asMap());
                return item;
            }).collect(Collectors.toList());
        }
    }

    @GetMapping("/graph")
    public Map<String, Object> getFullGraph() {
        try (Session session = driver.session(SessionConfig.forDatabase(database))) {
            // Nodes
            var nodeRecords = session.run(
                "MATCH (n) WHERE n:Character OR n:Legion OR n:Event OR n:Planet OR n:Faction " +
                "RETURN elementId(n) AS id, labels(n)[0] AS type, properties(n) AS props"
            );
            List<Map<String, Object>> nodes = nodeRecords.stream().map(r -> {
                Map<String, Object> node = new LinkedHashMap<>();
                node.put("id", r.get("id").asString());
                node.put("type", r.get("type").asString());
                node.put("props", r.get("props").asMap());
                return node;
            }).collect(Collectors.toList());

            // Edges
            var edgeRecords = session.run(
                "MATCH (a)-[r]->(b) " +
                "WHERE (a:Character OR a:Legion OR a:Event OR a:Planet OR a:Faction) " +
                "  AND (b:Character OR b:Legion OR b:Event OR b:Planet OR b:Faction) " +
                "RETURN elementId(a) AS source, elementId(b) AS target, type(r) AS type, elementId(r) AS id"
            );
            List<Map<String, Object>> edges = edgeRecords.stream().map(r -> {
                Map<String, Object> edge = new LinkedHashMap<>();
                edge.put("id", r.get("id").asString());
                edge.put("source", r.get("source").asString());
                edge.put("target", r.get("target").asString());
                edge.put("type", r.get("type").asString());
                return edge;
            }).collect(Collectors.toList());

            return Map.of("nodes", nodes, "edges", edges);
        }
    }

    private List<Map<String, Object>> queryConnections(String name, String label) {
        try (Session session = driver.session(SessionConfig.forDatabase(database))) {
            var records = session.run(
                "MATCH (n:" + label + " {name: $name})-[r]-(m) " +
                "RETURN DISTINCT type(r) AS relType, labels(m)[0] AS nodeType, m.name AS nodeName",
                Map.of("name", name)
            );
            return records.stream().map(r -> {
                Map<String, Object> conn = new LinkedHashMap<>();
                conn.put("relType", r.get("relType").asString());
                conn.put("nodeType", r.get("nodeType").asString());
                conn.put("nodeName", r.get("nodeName").asString());
                return conn;
            }).collect(Collectors.toList());
        }
    }
}
