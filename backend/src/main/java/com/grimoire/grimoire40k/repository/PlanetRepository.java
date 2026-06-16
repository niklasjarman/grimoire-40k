package com.grimoire.grimoire40k.repository;

import com.grimoire.grimoire40k.model.PlanetNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface PlanetRepository extends Neo4jRepository<PlanetNode, String> {
}
