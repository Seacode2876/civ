package com.civcraft.manager;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.Civilization;
import com.civcraft.model.Town;
import com.civcraft.model.War;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;

public class WarManager {
    private final CivCraftPlugin plugin;
    private final Map<String, War> wars; // war id -> war
    private final Map<String, String> controlBlocks; // locKey -> town name (lowercase)

    public WarManager(CivCraftPlugin plugin) {
        this.plugin = plugin;
        this.wars = new HashMap<>();
        this.controlBlocks = new HashMap<>();
    }

    public boolean declareWar(String attackerName, String defenderName) {
        Civilization attacker = plugin.getCivManager().getCiv(attackerName);
        Civilization defender = plugin.getCivManager().getCiv(defenderName);
        if (attacker == null || defender == null) return false;
        if (attacker.isAtWarWith(defenderName)) return false;

        War war = new War(attackerName, defenderName);
        wars.put(war.getId(), war);
        attacker.getWars().put(defenderName.toLowerCase(), true);
        defender.getWars().put(attackerName.toLowerCase(), true);

        notifyCiv(attacker, "§c[War] Your civilization is now at war with §e" + defender.getName() + "§c!");
        notifyCiv(defender, "§c[War] §e" + attacker.getName() + " §chas declared war on your civilization!");
        plugin.getServer().broadcastMessage("§6[CivCraft] §e" + attacker.getName() + " §chas declared war on §e" + defender.getName() + "§c!");
        return true;
    }

    public boolean proposePeace(String civ1Name, String civ2Name) {
        Civilization civ1 = plugin.getCivManager().getCiv(civ1Name);
        Civilization civ2 = plugin.getCivManager().getCiv(civ2Name);
        if (civ1 == null || civ2 == null) return false;
        if (!civ1.isAtWarWith(civ2Name)) return false;

        civ1.getWars().remove(civ2Name.toLowerCase());
        civ2.getWars().remove(civ1Name.toLowerCase());

        wars.values().stream()
                .filter(w -> w.involves(civ1Name) && w.involves(civ2Name) && w.isActive())
                .forEach(w -> w.setActive(false));

        notifyCiv(civ1, "§a[CivCraft] Peace has been declared with §e" + civ2.getName() + "§a.");
        notifyCiv(civ2, "§a[CivCraft] Peace has been declared with §e" + civ1.getName() + "§a.");
        plugin.getServer().broadcastMessage("§6[CivCraft] §e" + civ1Name + " §aand §e" + civ2Name + " §ahave made peace.");
        return true;
    }

    public void registerControlBlock(Town town, Location loc) {
        town.setControlBlockLocation(loc);
        controlBlocks.put(locKey(loc), town.getName().toLowerCase());
    }

    public String getControlBlockTown(Location loc) {
        return controlBlocks.get(locKey(loc));
    }

    public boolean onControlBlockDestroyed(Location loc, Player breaker) {
        String townName = controlBlocks.get(locKey(loc));
        if (townName == null) return false;

        Town town = plugin.getTownManager().getTown(townName);
        if (town == null) return false;

        Civilization breakerCiv = plugin.getCivManager().getCivByPlayer(breaker.getUniqueId());
        if (breakerCiv == null) {
            breaker.sendMessage("§cYou must be in a civilization to capture towns!");
            loc.getBlock().setType(Material.BEACON);
            return false;
        }

        if (!breakerCiv.isAtWarWith(town.getCivName())) {
            breaker.sendMessage("§cYou are not at war with §e" + town.getCivName() + "§c!");
            loc.getBlock().setType(Material.BEACON);
            return false;
        }

        // Capture the town
        String oldCivName = town.getCivName();
        Civilization oldCiv = plugin.getCivManager().getCiv(oldCivName);

        town.setCivName(breakerCiv.getName());
        if (oldCiv != null) oldCiv.getTowns().remove(townName);
        breakerCiv.getTowns().add(townName);

        // Update war score
        wars.values().stream()
                .filter(w -> w.involves(breakerCiv.getName()) && w.involves(oldCivName) && w.isActive())
                .findFirst()
                .ifPresent(w -> {
                    if (w.getAttackerCiv().equalsIgnoreCase(breakerCiv.getName())) {
                        w.addAttackerScore(100);
                    } else {
                        w.addDefenderScore(100);
                    }
                });

        // Remove old control block entry, place beacon, re-register
        controlBlocks.remove(locKey(loc));
        loc.getBlock().setType(Material.BEACON);
        registerControlBlock(town, loc);

        plugin.getServer().broadcastMessage("§6[CivCraft] §e" + breakerCiv.getName()
                + " §ahas captured the town of §e" + town.getName()
                + " §afrom §e" + oldCivName + "§a!");
        return true;
    }

    private void notifyCiv(Civilization civ, String message) {
        for (UUID memberId : civ.getMembers()) {
            Player player = plugin.getServer().getPlayer(memberId);
            if (player != null) player.sendMessage(message);
        }
    }

    private String locKey(Location loc) {
        return loc.getWorld().getName() + "," + loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
    }

    public Collection<War> getAllWars() { return wars.values(); }
    public Map<String, War> getWars() { return wars; }
    public Map<String, String> getControlBlocks() { return controlBlocks; }
}
