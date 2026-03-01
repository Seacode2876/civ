package com.civcraft.model;

import org.bukkit.Location;

public class Structure {
    private final String id;
    private final String type;
    private final String townName;
    private Location location;
    private boolean complete;
    private int constructionProgress;

    public Structure(String id, String type, String townName, Location location) {
        this.id = id;
        this.type = type;
        this.townName = townName;
        this.location = location;
        this.complete = false;
        this.constructionProgress = 0;
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public String getTownName() { return townName; }
    public Location getLocation() { return location; }
    public void setLocation(Location loc) { this.location = loc; }
    public boolean isComplete() { return complete; }
    public void setComplete(boolean complete) { this.complete = complete; }
    public int getConstructionProgress() { return constructionProgress; }
    public void addProgress(int hammers) { this.constructionProgress += hammers; }
}
