package com.grimoire.grimoire40k.repository;

import com.grimoire.grimoire40k.model.FactionNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface FactionRepository extends Neo4jRepository<FactionNode, String> {
}
