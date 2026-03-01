package com.civcraft.manager;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.ChunkCoord;
import com.civcraft.model.Civilization;
import com.civcraft.model.Town;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;

public class TownManager {
    private final CivCraftPlugin plugin;
    private final Map<String, Town> towns; // lowercase name -> town
    private final Map<UUID, String> mayorTowns; // player uuid -> town name (lowercase)
    private final Map<ChunkCoord, String> chunkOwners; // chunk -> town name (lowercase)

    public TownManager(CivCraftPlugin plugin) {
        this.plugin = plugin;
        this.towns = new HashMap<>();
        this.mayorTowns = new HashMap<>();
        this.chunkOwners = new HashMap<>();
    }

    public boolean foundTown(Player mayor, String name, String civName) {
        if (towns.containsKey(name.toLowerCase())) return false;
        if (mayorTowns.containsKey(mayor.getUniqueId())) return false;

        // Check founding cost
        double cost = plugin.getConfig().getDouble("economy.town-found-cost", 50.0);
        Civilization civ = plugin.getCivManager().getCiv(civName);
        if (civ == null) return false;
        if (!civ.canAfford(cost)) return false;
        civ.setTreasury(civ.getTreasury() - cost);

        Town town = new Town(name, civName, mayor.getUniqueId(), mayor.getLocation());
        towns.put(name.toLowerCase(), town);
        mayorTowns.put(mayor.getUniqueId(), name.toLowerCase());

        for (ChunkCoord coord : town.getClaimedChunks()) {
            chunkOwners.put(coord, name.toLowerCase());
        }

        civ.getTowns().add(name.toLowerCase());
        if (civ.getCapital() == null) {
            civ.setCapital(name.toLowerCase());
            town.setCapital(true);
        }
        return true;
    }

    public boolean claimChunk(Town town, Chunk chunk) {
        ChunkCoord coord = new ChunkCoord(chunk);
        if (chunkOwners.containsKey(coord)) return false;
        if (!town.canClaim()) return false;

        town.getClaimedChunks().add(coord);
        chunkOwners.put(coord, town.getName().toLowerCase());
        return true;
    }

    public boolean unclaimChunk(Town town, Chunk chunk) {
        ChunkCoord coord = new ChunkCoord(chunk);
        if (!town.hasClaimedChunk(coord)) return false;

        town.getClaimedChunks().remove(coord);
        chunkOwners.remove(coord);
        return true;
    }

    public Town getTown(String name) { return towns.get(name.toLowerCase()); }

    public Town getTownByMayor(UUID playerId) {
        String name = mayorTowns.get(playerId);
        return name != null ? towns.get(name) : null;
    }

    public Town getTownAtChunk(Chunk chunk) {
        String name = chunkOwners.get(new ChunkCoord(chunk));
        return name != null ? towns.get(name) : null;
    }

    public Town getTownAtLocation(Location loc) {
        return getTownAtChunk(loc.getChunk());
    }

    public boolean deleteTown(String name) {
        Town town = getTown(name);
        if (town == null) return false;
        deleteTownInternal(name);
        Civilization civ = plugin.getCivManager().getCiv(town.getCivName());
        if (civ != null) civ.getTowns().remove(name.toLowerCase());
        return true;
    }

    // Internal deletion used by CivManager.disbandCiv without circular removal
    void deleteTownInternal(String name) {
        Town town = towns.get(name.toLowerCase());
        if (town == null) return;
        for (ChunkCoord coord : town.getClaimedChunks()) {
            chunkOwners.remove(coord);
        }
        mayorTowns.remove(town.getMayor());
        towns.remove(name.toLowerCase());
    }

    public Collection<Town> getAllTowns() { return towns.values(); }
    public Map<String, Town> getTowns() { return towns; }
    public Map<ChunkCoord, String> getChunkOwners() { return chunkOwners; }
    public Map<UUID, String> getMayorTowns() { return mayorTowns; }
}
