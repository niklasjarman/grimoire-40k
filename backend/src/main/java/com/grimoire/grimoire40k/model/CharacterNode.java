package com.grimoire.grimoire40k.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Character")
public class CharacterNode {

    @Id
    private String name;
    private String title;
    private String status;
    private String description;

    public CharacterNode() {}

    public CharacterNode(String name, String title, String status, String description) {
        this.name = name;
        this.title = title;
        this.status = status;
        this.description = description;
    }

    public String getName() { return name; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
    public String getDescription() { return description; }
}
