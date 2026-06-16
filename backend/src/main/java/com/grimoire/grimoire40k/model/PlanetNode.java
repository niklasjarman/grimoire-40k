package com.grimoire.grimoire40k.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Planet")
public class PlanetNode {

    @Id
    private String name;
    private String system;
    private String significance;

    public PlanetNode() {}

    public PlanetNode(String name, String system, String significance) {
        this.name = name;
        this.system = system;
        this.significance = significance;
    }

    public String getName() { return name; }
    public String getSystem() { return system; }
    public String getSignificance() { return significance; }
}
