package com.civcraft;

import com.civcraft.command.CivCommand;
import com.civcraft.command.TownCommand;
import com.civcraft.command.TechCommand;
import com.civcraft.command.WarCommand;
import com.civcraft.data.DataManager;
import com.civcraft.listener.BlockListener;
import com.civcraft.listener.PlayerListener;
import com.civcraft.listener.StructureListener;
import com.civcraft.manager.CivManager;
import com.civcraft.manager.StructureManager;
import com.civcraft.manager.TechManager;
import com.civcraft.manager.TownManager;
import com.civcraft.manager.WarManager;
import org.bukkit.plugin.java.JavaPlugin;

public class CivCraftPlugin extends JavaPlugin {
    private static CivCraftPlugin instance;

    private CivManager civManager;
    private TownManager townManager;
    private TechManager techManager;
    private StructureManager structureManager;
    private WarManager warManager;
    private DataManager dataManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // Initialize managers (order matters: war manager needed by town manager for control blocks)
        civManager = new CivManager(this);
        townManager = new TownManager(this);
        techManager = new TechManager(this);
        structureManager = new StructureManager(this);
        warManager = new WarManager(this);
        dataManager = new DataManager(this);

        // Load persisted data
        dataManager.loadAll();

        // Register commands
        getCommand("civ").setExecutor(new CivCommand(this));
        getCommand("town").setExecutor(new TownCommand(this));
        getCommand("tech").setExecutor(new TechCommand(this));
        getCommand("war").setExecutor(new WarCommand(this));

        // Register event listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockListener(this), this);
        getServer().getPluginManager().registerEvents(new StructureListener(this), this);

        // Scheduled tasks
        long researchInterval = getConfig().getLong("research.tick-interval-seconds", 300) * 20L;
        getServer().getScheduler().runTaskTimer(this, () -> techManager.tickResearch(), researchInterval, researchInterval);

        long upkeepInterval = 20L * 60 * 10; // every 10 minutes
        getServer().getScheduler().runTaskTimer(this, () -> civManager.tickUpkeep(), upkeepInterval, upkeepInterval);

        // Auto-save every 15 minutes
        getServer().getScheduler().runTaskTimer(this, () -> dataManager.saveAll(), 20L * 60 * 15, 20L * 60 * 15);

        getLogger().info("CivCraft v" + getDescription().getVersion() + " enabled!");
        getLogger().info("Loaded " + techManager.getTechnologies().size() + " technologies.");
        getLogger().info("Loaded " + structureManager.getStructureDefs().size() + " structure types.");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) dataManager.saveAll();
        getLogger().info("CivCraft disabled.");
    }

    public static CivCraftPlugin getInstance() { return instance; }

    public CivManager getCivManager() { return civManager; }
    public TownManager getTownManager() { return townManager; }
    public TechManager getTechManager() { return techManager; }
    public StructureManager getStructureManager() { return structureManager; }
    public WarManager getWarManager() { return warManager; }
    public DataManager getDataManager() { return dataManager; }
}
