package com.civcraft.manager;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.Civilization;
import com.civcraft.model.TechEra;
import com.civcraft.model.Technology;

import java.util.*;

public class TechManager {
    private final CivCraftPlugin plugin;
    private final Map<String, Technology> technologies;

    public TechManager(CivCraftPlugin plugin) {
        this.plugin = plugin;
        this.technologies = new LinkedHashMap<>();
        registerTechnologies();
    }

    private void registerTechnologies() {
        // Ancient Era - Starter techs (no prerequisites)
        reg("agriculture", "Agriculture", "Unlocks farming and granary",
                20, TechEra.ANCIENT, List.of(), List.of("GRANARY"), List.of());
        reg("animal_husbandry", "Animal Husbandry", "Unlocks stables and pastures",
                20, TechEra.ANCIENT, List.of(), List.of("STABLE"), List.of());
        reg("archery", "Archery", "Unlocks arrow towers and bows",
                20, TechEra.ANCIENT, List.of(), List.of("ARROW_TOWER"), List.of("BOW_RECIPE"));
        reg("bronze_working", "Bronze Working", "Unlocks stronger tools and barracks",
                20, TechEra.ANCIENT, List.of(), List.of("BARRACKS"), List.of("BRONZE_SWORD"));
        reg("pottery", "Pottery", "Unlocks storage and enables further research",
                15, TechEra.ANCIENT, List.of(), List.of(), List.of());

        // Ancient Era - Tier 2
        reg("writing", "Writing", "Unlocks library and scrolls",
                30, TechEra.ANCIENT, List.of("pottery"), List.of("LIBRARY"), List.of());
        reg("masonry", "Masonry", "Unlocks walls and advanced stone structures",
                30, TechEra.ANCIENT, List.of("bronze_working"), List.of("WALLS"), List.of());
        reg("the_wheel", "The Wheel", "Unlocks improved transport and mathematics",
                30, TechEra.ANCIENT, List.of("animal_husbandry"), List.of(), List.of());
        reg("sailing", "Sailing", "Unlocks harbor and trade ships",
                30, TechEra.ANCIENT, List.of("agriculture"), List.of("HARBOR"), List.of());
        reg("mining", "Mining", "Unlocks mine and quarry",
                25, TechEra.ANCIENT, List.of("agriculture"), List.of("MINE"), List.of());

        // Classical Era
        reg("philosophy", "Philosophy", "Unlocks temple and cultural bonuses",
                50, TechEra.CLASSICAL, List.of("writing"), List.of("TEMPLE"), List.of());
        reg("currency", "Currency", "Unlocks market and bank",
                50, TechEra.CLASSICAL, List.of("writing"), List.of("MARKET", "BANK"), List.of());
        reg("iron_working", "Iron Working", "Unlocks iron weapons, armor, and forge",
                60, TechEra.CLASSICAL, List.of("bronze_working"), List.of("FORGE"), List.of("IRON_SWORD", "IRON_ARMOR"));
        reg("horseback_riding", "Horseback Riding", "Unlocks cavalry and mounted units",
                55, TechEra.CLASSICAL, List.of("the_wheel"), List.of(), List.of());
        reg("mathematics", "Mathematics", "Unlocks cannon tower and advanced engineering",
                60, TechEra.CLASSICAL, List.of("the_wheel"), List.of("CANNON_TOWER"), List.of());

        // Medieval Era
        reg("education", "Education", "Unlocks university for advanced research",
                80, TechEra.MEDIEVAL, List.of("philosophy"), List.of("UNIVERSITY"), List.of());
        reg("engineering", "Engineering", "Unlocks aqueduct and windmill",
                90, TechEra.MEDIEVAL, List.of("masonry", "mathematics"), List.of("AQUEDUCT", "WINDMILL"), List.of());
        reg("gunpowder", "Gunpowder", "Unlocks muskets and advanced weapons",
                100, TechEra.MEDIEVAL, List.of("iron_working"), List.of(), List.of("MUSKET_RECIPE"));
        reg("chivalry", "Chivalry", "Unlocks advanced military units",
                90, TechEra.MEDIEVAL, List.of("horseback_riding"), List.of(), List.of());
        reg("steel", "Steel", "Unlocks advanced weapons, armor, and smithy",
                110, TechEra.MEDIEVAL, List.of("iron_working"), List.of("SMITHY"), List.of("STEEL_SWORD"));

        // Renaissance Era
        reg("printing_press", "Printing Press", "Doubles library science output",
                140, TechEra.RENAISSANCE, List.of("education"), List.of(), List.of());
        reg("astronomy", "Astronomy", "Unlocks observatory and improved navigation",
                150, TechEra.RENAISSANCE, List.of("mathematics"), List.of("OBSERVATORY"), List.of());
        reg("economics", "Economics", "Unlocks trading post and economic bonuses",
                160, TechEra.RENAISSANCE, List.of("currency"), List.of("TRADING_POST"), List.of());

        // Industrial Era
        reg("industrialization", "Industrialization", "Unlocks factory and steam power",
                200, TechEra.INDUSTRIAL, List.of("engineering"), List.of("FACTORY"), List.of());
        reg("rifling", "Rifling", "Unlocks rifles and advanced military equipment",
                220, TechEra.INDUSTRIAL, List.of("gunpowder"), List.of(), List.of("RIFLE_RECIPE"));
        reg("dynamite", "Dynamite", "Unlocks powerful explosive materials",
                250, TechEra.INDUSTRIAL, List.of("steel", "gunpowder"), List.of(), List.of("DYNAMITE_RECIPE"));
    }

    private void reg(String id, String name, String desc, int cost, TechEra era,
                     List<String> prereqs, List<String> structures, List<String> recipes) {
        technologies.put(id, new Technology(id, name, desc, cost, era, prereqs, structures, recipes));
    }

    public Technology getTech(String id) {
        return id != null ? technologies.get(id.toLowerCase()) : null;
    }

    public Collection<Technology> getAllTechs() { return technologies.values(); }
    public Map<String, Technology> getTechnologies() { return technologies; }

    public boolean canResearch(Civilization civ, String techId) {
        Technology tech = getTech(techId);
        if (tech == null) return false;
        if (civ.hasResearched(techId)) return false;
        if (civ.getCurrentResearch() != null) return false;

        for (String prereq : tech.getPrerequisites()) {
            if (!civ.hasResearched(prereq)) return false;
        }
        return true;
    }

    public boolean startResearch(Civilization civ, String techId) {
        if (!canResearch(civ, techId)) return false;
        civ.setCurrentResearch(techId);
        return true;
    }

    public void tickResearch() {
        for (Civilization civ : plugin.getCivManager().getAllCivs()) {
            if (civ.getCurrentResearch() == null) continue;

            Technology tech = getTech(civ.getCurrentResearch());
            if (tech == null) continue;

            civ.addResearchProgress(civ.getSciencePerTick());

            if (civ.getResearchProgress() >= tech.getCost()) {
                completeResearch(civ, tech);
            }
        }
    }

    private void completeResearch(Civilization civ, Technology tech) {
        civ.getResearchedTechs().add(tech.getId());
        civ.setCurrentResearch(null);
        civ.setResearchProgress(0);

        // If Library was unlocked, update science
        if (tech.getUnlockedStructures().contains("LIBRARY")) {
            // Science boost applied when structure is actually built
        }

        for (UUID memberId : civ.getMembers()) {
            org.bukkit.entity.Player player = plugin.getServer().getPlayer(memberId);
            if (player != null) {
                player.sendMessage("§6[CivCraft] §aYour civilization completed research: §e" + tech.getDisplayName());
            }
        }
    }
}
