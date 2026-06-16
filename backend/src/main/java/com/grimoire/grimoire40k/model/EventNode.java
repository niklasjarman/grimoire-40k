package com.grimoire.grimoire40k.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Event")
public class EventNode {

    @Id
    private String name;
    private String dateInLore;
    private String description;
    private String outcome;

    public EventNode() {}

    public EventNode(String name, String dateInLore, String description, String outcome) {
        this.name = name;
        this.dateInLore = dateInLore;
        this.description = description;
        this.outcome = outcome;
    }

    public String getName() { return name; }
    public String getDateInLore() { return dateInLore; }
    public String getDescription() { return description; }
    public String getOutcome() { return outcome; }
}
