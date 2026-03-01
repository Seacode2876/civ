package com.civcraft.listener;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.Civilization;
import com.civcraft.model.Town;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerListener implements Listener {
    private final CivCraftPlugin plugin;

    public PlayerListener(CivCraftPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Civilization civ = plugin.getCivManager().getCivByPlayer(event.getPlayer().getUniqueId());
        if (civ != null) {
            event.getPlayer().sendMessage("§6[CivCraft] §aWelcome back! Civilization: §e" + civ.getName());
        } else {
            event.getPlayer().sendMessage("§6[CivCraft] §aWelcome! Use §e/civ create <name> §ato found a civilization.");
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        // Only check when moving to a new chunk
        if (event.getFrom().getChunk().equals(event.getTo().getChunk())) return;

        Town fromTown = plugin.getTownManager().getTownAtChunk(event.getFrom().getChunk());
        Town toTown = plugin.getTownManager().getTownAtChunk(event.getTo().getChunk());

        if (fromTown == toTown) return;

        if (toTown != null) {
            Civilization civOfTown = plugin.getCivManager().getCiv(toTown.getCivName());
            String civTag = civOfTown != null ? "§7[§f" + civOfTown.getName() + "§7] " : "";
            event.getPlayer().sendMessage(civTag + "§eEntering: §f" + toTown.getName());
        } else if (fromTown != null) {
            event.getPlayer().sendMessage("§7Leaving §f" + fromTown.getName() + "§7. (Wilderness)");
        }
    }
}
