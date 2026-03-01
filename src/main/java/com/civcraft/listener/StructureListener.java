package com.civcraft.listener;

import com.civcraft.CivCraftPlugin;
import com.civcraft.manager.StructureManager;
import com.civcraft.model.Civilization;
import com.civcraft.model.Structure;
import com.civcraft.model.Town;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;

public class StructureListener implements Listener {
    private final CivCraftPlugin plugin;

    public StructureListener(CivCraftPlugin plugin) { this.plugin = plugin; }

    /**
     * Players can register a structure by placing a sign with:
     *   Line 1: [CivCraft]
     *   Line 2: STRUCTURE_ID (e.g. LIBRARY)
     */
    @EventHandler
    public void onSignChange(SignChangeEvent event) {
        String line0 = event.getLine(0);
        if (line0 == null || !line0.equalsIgnoreCase("[CivCraft]")) return;

        String structureType = event.getLine(1);
        if (structureType == null || structureType.isBlank()) return;
        structureType = structureType.toUpperCase().trim();

        StructureManager.StructureDef def = plugin.getStructureManager().getStructureDef(structureType);
        if (def == null) {
            event.getPlayer().sendMessage("§cUnknown structure: §e" + structureType
                    + "§c. Use /town structures to see valid names.");
            event.setCancelled(true);
            return;
        }

        Town town = plugin.getTownManager().getTownAtLocation(event.getBlock().getLocation());
        if (town == null) {
            event.getPlayer().sendMessage("§cYou must be in a town to place structure signs.");
            event.setCancelled(true);
            return;
        }

        Civilization civ = plugin.getCivManager().getCivByPlayer(event.getPlayer().getUniqueId());
        if (civ == null || !civ.getName().equalsIgnoreCase(town.getCivName())) {
            event.getPlayer().sendMessage("§cThis is not your civilization's town.");
            event.setCancelled(true);
            return;
        }

        if (!town.isMayor(event.getPlayer().getUniqueId())) {
            event.getPlayer().sendMessage("§cOnly the town mayor can place structure signs.");
            event.setCancelled(true);
            return;
        }

        if (def.getRequiredTech() != null && !civ.hasResearched(def.getRequiredTech())) {
            event.getPlayer().sendMessage("§cRequires technology: §e" + def.getRequiredTech());
            event.setCancelled(true);
            return;
        }

        if (!civ.canAfford(def.getGoldCost())) {
            event.getPlayer().sendMessage("§cNot enough coins! Need §e" + def.getGoldCost()
                    + " §c| Treasury: §e" + String.format("%.1f", civ.getTreasury()));
            event.setCancelled(true);
            return;
        }

        Structure structure = plugin.getStructureManager()
                .buildStructure(event.getPlayer(), town, structureType, event.getBlock().getLocation());

        if (structure != null) {
            event.setLine(0, "§6[CivCraft]");
            event.setLine(1, "§e" + def.getDisplayName());
            event.setLine(2, "§a" + town.getName());
            event.setLine(3, "§7" + civ.getName());
            event.getPlayer().sendMessage("§a[CivCraft] §e" + def.getDisplayName() + " §aregistered in §e" + town.getName() + "§a!");
        }
    }
}
