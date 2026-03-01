package com.civcraft.model;

public enum TechEra {
    ANCIENT("Ancient"),
    CLASSICAL("Classical"),
    MEDIEVAL("Medieval"),
    RENAISSANCE("Renaissance"),
    INDUSTRIAL("Industrial");

    private final String displayName;

    TechEra(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
