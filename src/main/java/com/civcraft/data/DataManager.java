package com.civcraft.data;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DataManager {
    private final CivCraftPlugin plugin;
    private final File dataFolder;

    public DataManager(CivCraftPlugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "data");
        if (!dataFolder.exists()) dataFolder.mkdirs();
    }

    public void saveAll() {
        saveCivs();
        saveTowns();
        saveWars();
        plugin.getLogger().info("CivCraft data saved.");
    }

    public void loadAll() {
        loadCivs();
        loadTowns();
        loadWars();
        plugin.getLogger().info("CivCraft data loaded.");
    }

    // ---- Civilizations ----

    private void saveCivs() {
        File file = new File(dataFolder, "civs.yml");
        YamlConfiguration config = new YamlConfiguration();

        for (Civilization civ : plugin.getCivManager().getAllCivs()) {
            String base = "civs." + civ.getName();
            config.set(base + ".leader", civ.getLeader().toString());
            config.set(base + ".members", civ.getMembers().stream().map(UUID::toString).toList());
            config.set(base + ".towns", new ArrayList<>(civ.getTowns()));
            config.set(base + ".capital", civ.getCapital());
            config.set(base + ".treasury", civ.getTreasury());
            config.set(base + ".researchedTechs", new ArrayList<>(civ.getResearchedTechs()));
            config.set(base + ".currentResearch", civ.getCurrentResearch());
            config.set(base + ".researchProgress", civ.getResearchProgress());
            config.set(base + ".sciencePerTick", civ.getSciencePerTick());
            config.set(base + ".wars", new ArrayList<>(civ.getWars().keySet()));
        }

        try { config.save(file); }
        catch (IOException e) { plugin.getLogger().severe("Failed to save civs.yml: " + e.getMessage()); }
    }

    private void loadCivs() {
        File file = new File(dataFolder, "civs.yml");
        if (!file.exists()) return;

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        if (!config.isConfigurationSection("civs")) return;

        for (String name : config.getConfigurationSection("civs").getKeys(false)) {
            String base = "civs." + name;
            UUID leader = UUID.fromString(config.getString(base + ".leader"));

            Civilization civ = new Civilization(name, leader);
            civ.getMembers().clear();

            for (String m : config.getStringList(base + ".members"))
                civ.getMembers().add(UUID.fromString(m));
            civ.getTowns().addAll(config.getStringList(base + ".towns"));
            civ.setCapital(config.getString(base + ".capital"));
            civ.setTreasury(config.getDouble(base + ".treasury"));
            civ.getResearchedTechs().addAll(config.getStringList(base + ".researchedTechs"));
            String curResearch = config.getString(base + ".currentResearch");
            if (curResearch != null) {
                civ.setCurrentResearch(curResearch);
                civ.setResearchProgress(config.getInt(base + ".researchProgress"));
            }
            civ.setSciencePerTick(config.getInt(base + ".sciencePerTick", 1));

            for (String warCiv : config.getStringList(base + ".wars"))
                civ.getWars().put(warCiv, true);

            plugin.getCivManager().getCivs().put(name.toLowerCase(), civ);
            for (UUID member : civ.getMembers())
                plugin.getCivManager().getPlayerCivs().put(member, name.toLowerCase());
        }
    }

    // ---- Towns ----

    private void saveTowns() {
        File file = new File(dataFolder, "towns.yml");
        YamlConfiguration config = new YamlConfiguration();

        for (Town town : plugin.getTownManager().getAllTowns()) {
            String base = "towns." + town.getName();
            config.set(base + ".civ", town.getCivName());
            config.set(base + ".mayor", town.getMayor().toString());
            config.set(base + ".citizens", town.getCitizens().stream().map(UUID::toString).toList());
            config.set(base + ".isCapital", town.isCapital());
            config.set(base + ".treasury", town.getTreasury());
            config.set(base + ".hammers", town.getHammers());
            config.set(base + ".maxClaims", town.getMaxClaims());

            if (town.getSpawnLocation() != null)
                config.set(base + ".spawn", serializeLoc(town.getSpawnLocation()));
            if (town.getControlBlockLocation() != null)
                config.set(base + ".controlBlock", serializeLoc(town.getControlBlockLocation()));

            List<String> chunks = new ArrayList<>();
            for (ChunkCoord coord : town.getClaimedChunks()) chunks.add(coord.toString());
            config.set(base + ".chunks", chunks);

            for (Structure s : town.getStructures().values()) {
                String sBase = base + ".structures." + s.getId();
                config.set(sBase + ".type", s.getType());
                config.set(sBase + ".complete", s.isComplete());
                if (s.getLocation() != null)
                    config.set(sBase + ".location", serializeLoc(s.getLocation()));
            }
        }

        try { config.save(file); }
        catch (IOException e) { plugin.getLogger().severe("Failed to save towns.yml: " + e.getMessage()); }
    }

    private void loadTowns() {
        File file = new File(dataFolder, "towns.yml");
        if (!file.exists()) return;

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        if (!config.isConfigurationSection("towns")) return;

        for (String name : config.getConfigurationSection("towns").getKeys(false)) {
            String base = "towns." + name;
            String civName = config.getString(base + ".civ");
            UUID mayor = UUID.fromString(config.getString(base + ".mayor"));
            Location spawn = deserializeLoc(config.getString(base + ".spawn"));
            if (spawn == null) continue;

            Town town = new Town(name, civName, mayor, spawn);
            town.setCapital(config.getBoolean(base + ".isCapital"));
            town.addToTreasury(config.getDouble(base + ".treasury"));
            town.setHammers(config.getInt(base + ".hammers", 5));
            town.setMaxClaims(config.getInt(base + ".maxClaims", 8));

            town.getCitizens().clear();
            for (String c : config.getStringList(base + ".citizens"))
                town.getCitizens().add(UUID.fromString(c));

            // Reload claimed chunks
            town.getClaimedChunks().clear();
            for (String chunkStr : config.getStringList(base + ".chunks")) {
                ChunkCoord coord = ChunkCoord.fromString(chunkStr);
                town.getClaimedChunks().add(coord);
                plugin.getTownManager().getChunkOwners().put(coord, name.toLowerCase());
            }

            // Control block
            String cbStr = config.getString(base + ".controlBlock");
            if (cbStr != null) {
                Location cbLoc = deserializeLoc(cbStr);
                if (cbLoc != null) plugin.getWarManager().registerControlBlock(town, cbLoc);
            }

            // Structures
            if (config.isConfigurationSection(base + ".structures")) {
                for (String sId : config.getConfigurationSection(base + ".structures").getKeys(false)) {
                    String sBase = base + ".structures." + sId;
                    String type = config.getString(sBase + ".type");
                    boolean complete = config.getBoolean(sBase + ".complete");
                    Location loc = deserializeLoc(config.getString(sBase + ".location"));
                    Structure s = new Structure(sId, type, name, loc);
                    s.setComplete(complete);
                    town.getStructures().put(sId, s);
                }
            }

            plugin.getTownManager().getTowns().put(name.toLowerCase(), town);
            plugin.getTownManager().getMayorTowns().put(mayor, name.toLowerCase());
        }
    }

    // ---- Wars ----

    private void saveWars() {
        File file = new File(dataFolder, "wars.yml");
        YamlConfiguration config = new YamlConfiguration();

        for (War war : plugin.getWarManager().getAllWars()) {
            if (!war.isActive()) continue;
            String base = "wars." + war.getId();
            config.set(base + ".attacker", war.getAttackerCiv());
            config.set(base + ".defender", war.getDefenderCiv());
            config.set(base + ".startTime", war.getStartTime());
            config.set(base + ".attackerScore", war.getAttackerScore());
            config.set(base + ".defenderScore", war.getDefenderScore());
        }

        try { config.save(file); }
        catch (IOException e) { plugin.getLogger().severe("Failed to save wars.yml: " + e.getMessage()); }
    }

    private void loadWars() {
        File file = new File(dataFolder, "wars.yml");
        if (!file.exists()) return;

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        if (!config.isConfigurationSection("wars")) return;

        for (String id : config.getConfigurationSection("wars").getKeys(false)) {
            String base = "wars." + id;
            String attacker = config.getString(base + ".attacker");
            String defender = config.getString(base + ".defender");
            War war = new War(attacker, defender);
            war.addAttackerScore(config.getInt(base + ".attackerScore"));
            war.addDefenderScore(config.getInt(base + ".defenderScore"));
            plugin.getWarManager().getWars().put(war.getId(), war);
        }
    }

    // ---- Helpers ----

    private String serializeLoc(Location loc) {
        return loc.getWorld().getName() + ","
                + loc.getX() + "," + loc.getY() + "," + loc.getZ() + ","
                + loc.getYaw() + "," + loc.getPitch();
    }

    private Location deserializeLoc(String s) {
        if (s == null) return null;
        try {
            String[] p = s.split(",");
            World world = Bukkit.getWorld(p[0]);
            if (world == null) return null;
            return new Location(world,
                    Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]),
                    Float.parseFloat(p[4]), Float.parseFloat(p[5]));
        } catch (Exception e) {
            return null;
        }
    }
}
