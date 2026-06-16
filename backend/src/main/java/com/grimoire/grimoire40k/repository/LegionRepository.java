package com.grimoire.grimoire40k.repository;

import com.grimoire.grimoire40k.model.LegionNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;

import java.util.List;

public interface LegionRepository extends Neo4jRepository<LegionNode, String> {

    @Query("MATCH (l:Legion) RETURN l ORDER BY l.number")
    List<LegionNode> findAllOrderedByNumber();
}
