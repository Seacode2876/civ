package com.civcraft.manager;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.Civilization;
import com.civcraft.model.Structure;
import com.civcraft.model.Town;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;

public class StructureManager {
    private final CivCraftPlugin plugin;
    private final Map<String, StructureDef> structureDefs;
    private final Map<String, String> locationStructures; // locKey -> structureId

    public StructureManager(CivCraftPlugin plugin) {
        this.plugin = plugin;
        this.structureDefs = new LinkedHashMap<>();
        this.locationStructures = new HashMap<>();
        registerStructures();
    }

    private void registerStructures() {
        // No tech required
        def("TOWN_HALL", "Town Hall", null, 10, 0, 1,
                Map.of("defense", 5));
        def("CAMP", "Camp", null, 5, 0, 1,
                Map.of("storage", 1));

        // Agriculture
        def("GRANARY", "Granary", "agriculture", 30, 50, 1,
                Map.of("growth", 2));

        // Bronze Working
        def("BARRACKS", "Barracks", "bronze_working", 40, 75, 1,
                Map.of("defense", 10, "attack", 5));

        // Archery
        def("ARROW_TOWER", "Arrow Tower", "archery", 25, 40, 3,
                Map.of("defense", 8));

        // Animal Husbandry
        def("STABLE", "Stable", "animal_husbandry", 35, 60, 1,
                Map.of("production", 3));

        // Writing
        def("LIBRARY", "Library", "writing", 40, 80, 1,
                Map.of("science", 3));

        // Masonry
        def("WALLS", "Walls", "masonry", 60, 100, 1,
                Map.of("defense", 15));

        // Sailing
        def("HARBOR", "Harbor", "sailing", 50, 90, 1,
                Map.of("trade", 5, "production", 2));

        // Mining
        def("MINE", "Mine", "mining", 30, 50, 2,
                Map.of("production", 5));

        // Philosophy
        def("TEMPLE", "Temple", "philosophy", 50, 100, 1,
                Map.of("culture", 5, "happiness", 3));

        // Currency
        def("MARKET", "Market", "currency", 55, 110, 1,
                Map.of("trade", 8, "gold", 5));
        def("BANK", "Bank", "currency", 70, 150, 1,
                Map.of("gold", 10));

        // Iron Working
        def("FORGE", "Forge", "iron_working", 60, 120, 1,
                Map.of("production", 8));

        // Mathematics
        def("CANNON_TOWER", "Cannon Tower", "mathematics", 80, 160, 2,
                Map.of("defense", 20));

        // Education
        def("UNIVERSITY", "University", "education", 90, 200, 1,
                Map.of("science", 8));

        // Engineering
        def("AQUEDUCT", "Aqueduct", "engineering", 70, 140, 1,
                Map.of("growth", 5, "happiness", 2));
        def("WINDMILL", "Windmill", "engineering", 60, 120, 1,
                Map.of("production", 6));

        // Steel
        def("SMITHY", "Smithy", "steel", 80, 160, 1,
                Map.of("production", 10));

        // Astronomy
        def("OBSERVATORY", "Observatory", "astronomy", 100, 200, 1,
                Map.of("science", 10));

        // Economics
        def("TRADING_POST", "Trading Post", "economics", 90, 180, 1,
                Map.of("gold", 15, "trade", 12));

        // Industrialization
        def("FACTORY", "Factory", "industrialization", 150, 300, 1,
                Map.of("production", 20));
    }

    private void def(String id, String name, String tech, int hammers, int gold, int max,
                     Map<String, Integer> effects) {
        structureDefs.put(id, new StructureDef(id, name, tech, hammers, gold, max, effects));
    }

    public StructureDef getStructureDef(String id) {
        return id != null ? structureDefs.get(id.toUpperCase()) : null;
    }

    public Map<String, StructureDef> getStructureDefs() { return structureDefs; }

    public boolean canBuild(Civilization civ, Town town, String structureId) {
        StructureDef def = getStructureDef(structureId);
        if (def == null) return false;

        if (def.getRequiredTech() != null && !civ.hasResearched(def.getRequiredTech())) return false;

        long existing = town.getStructures().values().stream()
                .filter(s -> s.getType().equals(structureId.toUpperCase())).count();
        if (def.getMaxPerTown() > 0 && existing >= def.getMaxPerTown()) return false;

        if (!civ.canAfford(def.getGoldCost())) return false;

        return true;
    }

    public Structure buildStructure(Player player, Town town, String structureId, Location loc) {
        Civilization civ = plugin.getCivManager().getCiv(town.getCivName());
        if (civ == null || !canBuild(civ, town, structureId)) return null;

        StructureDef def = getStructureDef(structureId);
        String id = UUID.randomUUID().toString().substring(0, 8);
        Structure structure = new Structure(id, structureId.toUpperCase(), town.getName(), loc);

        civ.setTreasury(civ.getTreasury() - def.getGoldCost());
        town.getStructures().put(id, structure);
        if (loc != null) locationStructures.put(locKey(loc), id);
        structure.setComplete(true);

        // Apply science bonus for libraries
        if (structureId.equalsIgnoreCase("LIBRARY")) {
            int bonus = def.getEffects().getOrDefault("science", 0);
            civ.setSciencePerTick(civ.getSciencePerTick() + bonus);
        }

        return structure;
    }

    public void removeStructure(Town town, Location loc) {
        String id = locationStructures.remove(locKey(loc));
        if (id != null) town.getStructures().remove(id);
    }

    public String getStructureIdAtLocation(Location loc) {
        return locationStructures.get(locKey(loc));
    }

    private String locKey(Location loc) {
        return loc.getWorld().getName() + "," + loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
    }

    public static class StructureDef {
        private final String id;
        private final String displayName;
        private final String requiredTech;
        private final int hammerCost;
        private final int goldCost;
        private final int maxPerTown;
        private final Map<String, Integer> effects;

        public StructureDef(String id, String displayName, String requiredTech,
                            int hammerCost, int goldCost, int maxPerTown, Map<String, Integer> effects) {
            this.id = id;
            this.displayName = displayName;
            this.requiredTech = requiredTech;
            this.hammerCost = hammerCost;
            this.goldCost = goldCost;
            this.maxPerTown = maxPerTown;
            this.effects = effects;
        }

        public String getId() { return id; }
        public String getDisplayName() { return displayName; }
        public String getRequiredTech() { return requiredTech; }
        public int getHammerCost() { return hammerCost; }
        public int getGoldCost() { return goldCost; }
        public int getMaxPerTown() { return maxPerTown; }
        public Map<String, Integer> getEffects() { return effects; }
    }
}
