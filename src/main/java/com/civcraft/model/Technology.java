package com.civcraft.model;

import java.util.List;

public class Technology {
    private final String id;
    private final String displayName;
    private final String description;
    private final int cost;
    private final List<String> prerequisites;
    private final List<String> unlockedStructures;
    private final List<String> unlockedRecipes;
    private final TechEra era;

    public Technology(String id, String displayName, String description, int cost,
                      TechEra era, List<String> prerequisites,
                      List<String> unlockedStructures, List<String> unlockedRecipes) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.cost = cost;
        this.era = era;
        this.prerequisites = prerequisites;
        this.unlockedStructures = unlockedStructures;
        this.unlockedRecipes = unlockedRecipes;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getCost() { return cost; }
    public List<String> getPrerequisites() { return prerequisites; }
    public List<String> getUnlockedStructures() { return unlockedStructures; }
    public List<String> getUnlockedRecipes() { return unlockedRecipes; }
    public TechEra getEra() { return era; }
    public boolean hasPrerequisites() { return !prerequisites.isEmpty(); }
}
