package com.grimoire.grimoire40k.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Legion")
public class LegionNode {

    @Id
    private String name;
    private Integer number;
    private String primarch;
    private String allegiance;

    public LegionNode() {}

    public LegionNode(String name, Integer number, String primarch, String allegiance) {
        this.name = name;
        this.number = number;
        this.primarch = primarch;
        this.allegiance = allegiance;
    }

    public String getName() { return name; }
    public Integer getNumber() { return number; }
    public String getPrimarch() { return primarch; }
    public String getAllegiance() { return allegiance; }
}
