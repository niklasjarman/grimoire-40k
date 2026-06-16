package com.grimoire.grimoire40k.repository;

import com.grimoire.grimoire40k.model.EventNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;

import java.util.List;

public interface EventRepository extends Neo4jRepository<EventNode, String> {

    @Query("MATCH (e:Event) RETURN e ORDER BY e.dateInLore")
    List<EventNode> findAllOrderedByDate();
}
