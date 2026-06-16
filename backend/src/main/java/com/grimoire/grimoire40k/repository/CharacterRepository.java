package com.grimoire.grimoire40k.repository;

import com.grimoire.grimoire40k.model.CharacterNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;

import java.util.List;
import java.util.Optional;

public interface CharacterRepository extends Neo4jRepository<CharacterNode, String> {

    @Query("MATCH (c:Character) RETURN c ORDER BY c.name")
    List<CharacterNode> findAllOrderedByName();

    @Query("MATCH (c:Character) WHERE toLower(c.name) CONTAINS toLower($query) RETURN c")
    List<CharacterNode> searchByName(String query);
}
