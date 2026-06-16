package com.grimoire.grimoire40k.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Faction")
public class FactionNode {

    @Id
    private String name;
    private String side;

    public FactionNode() {}

    public FactionNode(String name, String side) {
        this.name = name;
        this.side = side;
    }

    public String getName() { return name; }
    public String getSide() { return side; }
}
