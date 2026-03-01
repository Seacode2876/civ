package com.civcraft.model;

import java.util.*;

public class Civilization {
    private final String name;
    private UUID leader;
    private final Set<UUID> members;
    private final Set<String> towns;
    private String capital;
    private double treasury;
    private final Map<String, Boolean> wars; // civ name (lowercase) -> true
    private final Set<String> researchedTechs;
    private String currentResearch;
    private int researchProgress;
    private int sciencePerTick;

    public Civilization(String name, UUID leader) {
        this.name = name;
        this.leader = leader;
        this.members = new HashSet<>();
        this.members.add(leader);
        this.towns = new HashSet<>();
        this.treasury = 0.0;
        this.wars = new HashMap<>();
        this.researchedTechs = new HashSet<>();
        this.currentResearch = null;
        this.researchProgress = 0;
        this.sciencePerTick = 1;
    }

    public String getName() { return name; }
    public UUID getLeader() { return leader; }
    public void setLeader(UUID leader) { this.leader = leader; }
    public Set<UUID> getMembers() { return members; }
    public Set<String> getTowns() { return towns; }
    public String getCapital() { return capital; }
    public void setCapital(String capital) { this.capital = capital; }
    public double getTreasury() { return treasury; }
    public void setTreasury(double treasury) { this.treasury = treasury; }
    public void addToTreasury(double amount) { this.treasury += amount; }
    public boolean canAfford(double amount) { return treasury >= amount; }
    public Map<String, Boolean> getWars() { return wars; }
    public boolean isAtWarWith(String civName) { return wars.getOrDefault(civName.toLowerCase(), false); }
    public Set<String> getResearchedTechs() { return researchedTechs; }
    public boolean hasResearched(String techId) { return researchedTechs.contains(techId.toLowerCase()); }
    public String getCurrentResearch() { return currentResearch; }
    public void setCurrentResearch(String techId) { this.currentResearch = techId; this.researchProgress = 0; }
    public int getResearchProgress() { return researchProgress; }
    public void addResearchProgress(int amount) { this.researchProgress += amount; }
    public void setResearchProgress(int progress) { this.researchProgress = progress; }
    public int getSciencePerTick() { return sciencePerTick; }
    public void setSciencePerTick(int science) { this.sciencePerTick = science; }
    public boolean isMember(UUID uuid) { return members.contains(uuid); }
    public boolean isLeader(UUID uuid) { return leader.equals(uuid); }
}
