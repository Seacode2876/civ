package com.civcraft.manager;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.Civilization;
import org.bukkit.entity.Player;

import java.util.*;

public class CivManager {
    private final CivCraftPlugin plugin;
    private final Map<String, Civilization> civs; // lowercase name -> civ
    private final Map<UUID, String> playerCivs; // player uuid -> civ name (lowercase)

    public CivManager(CivCraftPlugin plugin) {
        this.plugin = plugin;
        this.civs = new HashMap<>();
        this.playerCivs = new HashMap<>();
    }

    public boolean createCiv(Player leader, String name) {
        if (civs.containsKey(name.toLowerCase())) return false;
        if (playerCivs.containsKey(leader.getUniqueId())) return false;

        Civilization civ = new Civilization(name, leader.getUniqueId());
        civs.put(name.toLowerCase(), civ);
        playerCivs.put(leader.getUniqueId(), name.toLowerCase());

        double startingTreasury = plugin.getConfig().getDouble("economy.starting-treasury", 100.0);
        civ.addToTreasury(startingTreasury);
        return true;
    }

    public boolean disbandCiv(String name) {
        Civilization civ = getCiv(name);
        if (civ == null) return false;

        for (UUID member : civ.getMembers()) {
            playerCivs.remove(member);
        }
        // Remove all towns from this civ
        for (String townName : civ.getTowns()) {
            plugin.getTownManager().deleteTownInternal(townName);
        }
        civs.remove(name.toLowerCase());
        return true;
    }

    public boolean addMember(String civName, Player player) {
        Civilization civ = getCiv(civName);
        if (civ == null || playerCivs.containsKey(player.getUniqueId())) return false;

        civ.getMembers().add(player.getUniqueId());
        playerCivs.put(player.getUniqueId(), civName.toLowerCase());
        return true;
    }

    public boolean removeMember(String civName, UUID playerId) {
        Civilization civ = getCiv(civName);
        if (civ == null) return false;
        if (civ.isLeader(playerId)) return false;

        civ.getMembers().remove(playerId);
        playerCivs.remove(playerId);
        return true;
    }

    public Civilization getCiv(String name) {
        return civs.get(name.toLowerCase());
    }

    public Civilization getCivByPlayer(UUID playerId) {
        String civName = playerCivs.get(playerId);
        return civName != null ? civs.get(civName) : null;
    }

    public boolean isInCiv(UUID playerId) {
        return playerCivs.containsKey(playerId);
    }

    public Collection<Civilization> getAllCivs() { return civs.values(); }
    public Map<String, Civilization> getCivs() { return civs; }
    public Map<UUID, String> getPlayerCivs() { return playerCivs; }

    public void tickUpkeep() {
        double upkeepPerTown = plugin.getConfig().getDouble("economy.town-upkeep", 5.0);
        for (Civilization civ : civs.values()) {
            double upkeep = civ.getTowns().size() * upkeepPerTown;
            civ.setTreasury(Math.max(0, civ.getTreasury() - upkeep));
        }
    }
}
