package com.civcraft.listener;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.Civilization;
import com.civcraft.model.Town;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockListener implements Listener {
    private final CivCraftPlugin plugin;

    public BlockListener(CivCraftPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.getConfig().getBoolean("protection.enable-land-protection", true)) return;

        Town town = plugin.getTownManager().getTownAtChunk(event.getBlock().getChunk());
        if (town == null) return; // Wilderness – allow

        // Handle control block destruction
        if (event.getBlock().getType() == Material.BEACON) {
            String controlTown = plugin.getWarManager().getControlBlockTown(event.getBlock().getLocation());
            if (controlTown != null) {
                event.setCancelled(true);
                plugin.getWarManager().onControlBlockDestroyed(event.getBlock().getLocation(), event.getPlayer());
                return;
            }
        }

        Civilization playerCiv = plugin.getCivManager().getCivByPlayer(event.getPlayer().getUniqueId());

        // Allow members of the owning civ
        if (playerCiv != null && playerCiv.getName().equalsIgnoreCase(town.getCivName())) return;

        // Allow enemies during war
        if (playerCiv != null && playerCiv.isAtWarWith(town.getCivName())
                && plugin.getConfig().getBoolean("war.war-allows-block-break", true)) return;

        // Deny everyone else
        event.setCancelled(true);
        event.getPlayer().sendMessage("§cYou cannot break blocks in §e" + town.getName() + "§c!");
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!plugin.getConfig().getBoolean("protection.enable-land-protection", true)) return;

        Town town = plugin.getTownManager().getTownAtChunk(event.getBlock().getChunk());
        if (town == null) return; // Wilderness – allow

        Civilization playerCiv = plugin.getCivManager().getCivByPlayer(event.getPlayer().getUniqueId());

        if (playerCiv != null && playerCiv.getName().equalsIgnoreCase(town.getCivName())) return;

        if (playerCiv != null && playerCiv.isAtWarWith(town.getCivName())
                && plugin.getConfig().getBoolean("war.war-allows-block-break", true)) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage("§cYou cannot place blocks in §e" + town.getName() + "§c!");
    }
}
