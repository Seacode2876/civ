package com.civcraft.model;

import org.bukkit.Location;
import java.util.*;

public class Town {
    private final String name;
    private String civName;
    private UUID mayor;
    private final Set<UUID> citizens;
    private final Set<ChunkCoord> claimedChunks;
    private final Map<String, Structure> structures; // structureId -> Structure
    private Location spawnLocation;
    private Location controlBlockLocation;
    private boolean isCapital;
    private double treasury;
    private int hammers;
    private int maxClaims;

    public Town(String name, String civName, UUID mayor, Location spawn) {
        this.name = name;
        this.civName = civName;
        this.mayor = mayor;
        this.citizens = new HashSet<>();
        this.citizens.add(mayor);
        this.claimedChunks = new HashSet<>();
        this.structures = new HashMap<>();
        this.spawnLocation = spawn;
        this.isCapital = false;
        this.treasury = 0.0;
        this.hammers = 5;
        this.maxClaims = 8;
        // Auto-claim the spawn chunk
        if (spawn != null) claimedChunks.add(new ChunkCoord(spawn.getChunk()));
    }

    public String getName() { return name; }
    public String getCivName() { return civName; }
    public void setCivName(String civName) { this.civName = civName; }
    public UUID getMayor() { return mayor; }
    public void setMayor(UUID mayor) { this.mayor = mayor; }
    public Set<UUID> getCitizens() { return citizens; }
    public Set<ChunkCoord> getClaimedChunks() { return claimedChunks; }
    public Map<String, Structure> getStructures() { return structures; }
    public Location getSpawnLocation() { return spawnLocation; }
    public void setSpawnLocation(Location loc) { this.spawnLocation = loc; }
    public Location getControlBlockLocation() { return controlBlockLocation; }
    public void setControlBlockLocation(Location loc) { this.controlBlockLocation = loc; }
    public boolean isCapital() { return isCapital; }
    public void setCapital(boolean capital) { this.isCapital = capital; }
    public double getTreasury() { return treasury; }
    public void addToTreasury(double amount) { this.treasury += amount; }
    public int getHammers() { return hammers; }
    public void setHammers(int hammers) { this.hammers = hammers; }
    public int getMaxClaims() { return maxClaims; }
    public void setMaxClaims(int max) { this.maxClaims = max; }

    public boolean isCitizen(UUID uuid) { return citizens.contains(uuid); }
    public boolean isMayor(UUID uuid) { return mayor.equals(uuid); }
    public boolean hasClaimedChunk(ChunkCoord coord) { return claimedChunks.contains(coord); }
    public boolean canClaim() { return claimedChunks.size() < maxClaims; }
    public boolean hasStructure(String type) {
        return structures.values().stream().anyMatch(s -> s.getType().equals(type.toUpperCase()));
    }
}
