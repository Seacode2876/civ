package com.civcraft.command;

import com.civcraft.CivCraftPlugin;
import com.civcraft.manager.StructureManager;
import com.civcraft.model.Civilization;
import com.civcraft.model.Structure;
import com.civcraft.model.Town;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TownCommand implements CommandExecutor {
    private final CivCraftPlugin plugin;

    public TownCommand(CivCraftPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }
        if (args.length == 0) { sendHelp(player); return true; }

        switch (args[0].toLowerCase()) {
            case "found" -> cmdFound(player, args);
            case "claim" -> cmdClaim(player);
            case "unclaim" -> cmdUnclaim(player);
            case "info" -> cmdInfo(player, args);
            case "spawn" -> cmdSpawn(player, args);
            case "build" -> cmdBuild(player, args);
            case "structures" -> cmdStructures(player);
            case "list" -> cmdList(player);
            case "setcontrol" -> cmdSetControl(player);
            default -> sendHelp(player);
        }
        return true;
    }

    private void cmdFound(Player player, String[] args) {
        if (args.length < 2) { player.sendMessage("§cUsage: /town found <name>"); return; }
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou must be in a civilization to found a town."); return; }

        String name = args[1];
        if (name.length() < 3 || name.length() > 32) {
            player.sendMessage("§cTown name must be 3-32 characters."); return;
        }
        if (plugin.getTownManager().getTownAtChunk(player.getLocation().getChunk()) != null) {
            player.sendMessage("§cThis chunk is already claimed by another town."); return;
        }

        double cost = plugin.getConfig().getDouble("economy.town-found-cost", 50.0);
        if (!civ.canAfford(cost)) {
            player.sendMessage("§cNot enough coins to found a town! Need §e" + cost
                    + " §ccurrent treasury: §e" + String.format("%.1f", civ.getTreasury())); return;
        }

        if (plugin.getTownManager().foundTown(player, name, civ.getName())) {
            player.sendMessage("§a[CivCraft] You have founded the town: §e" + name);
            plugin.getServer().broadcastMessage("§6[CivCraft] §eA new town has been founded: §f"
                    + name + " §ein §f" + civ.getName());
        } else {
            player.sendMessage("§cA town with that name already exists, or you already manage a town.");
        }
    }

    private void cmdClaim(Player player) {
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        Town town = plugin.getTownManager().getTownByMayor(player.getUniqueId());
        if (town == null) { player.sendMessage("§cYou must be the mayor of a town to claim chunks."); return; }
        Town existing = plugin.getTownManager().getTownAtChunk(player.getLocation().getChunk());
        if (existing != null) {
            player.sendMessage("§cThis chunk is already claimed by: §e" + existing.getName()); return;
        }
        if (plugin.getTownManager().claimChunk(town, player.getLocation().getChunk())) {
            player.sendMessage("§aChunk claimed! (§e" + town.getClaimedChunks().size()
                    + "§a/§e" + town.getMaxClaims() + "§a)");
        } else {
            player.sendMessage("§cMax claim limit reached (§e" + town.getMaxClaims() + "§c chunks).");
        }
    }

    private void cmdUnclaim(Player player) {
        Town town = plugin.getTownManager().getTownByMayor(player.getUniqueId());
        if (town == null) { player.sendMessage("§cYou must be the mayor of a town."); return; }
        if (plugin.getTownManager().unclaimChunk(town, player.getLocation().getChunk())) {
            player.sendMessage("§aChunk unclaimed.");
        } else {
            player.sendMessage("§cThis chunk is not claimed by your town.");
        }
    }

    private void cmdInfo(Player player, String[] args) {
        Town town;
        if (args.length >= 2) {
            town = plugin.getTownManager().getTown(args[1]);
            if (town == null) { player.sendMessage("§cTown not found."); return; }
        } else {
            town = plugin.getTownManager().getTownAtLocation(player.getLocation());
            if (town == null) { player.sendMessage("§cYou are not in a town. Try /town info <name>."); return; }
        }
        player.sendMessage("§6=== " + town.getName() + " ===");
        player.sendMessage("§eCivilization: §f" + town.getCivName());
        player.sendMessage("§eMayor: §f" + Bukkit.getOfflinePlayer(town.getMayor()).getName());
        player.sendMessage("§eCitizens: §f" + town.getCitizens().size());
        player.sendMessage("§eClaimed Chunks: §f" + town.getClaimedChunks().size() + "/" + town.getMaxClaims());
        player.sendMessage("§eStructures: §f" + town.getStructures().size());
        player.sendMessage("§eCapital: §f" + (town.isCapital() ? "§aYes" : "§7No"));
        player.sendMessage("§eTreasury: §f" + String.format("%.1f", town.getTreasury()) + " coins");
        if (!town.getStructures().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (Structure s : town.getStructures().values()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(s.getType());
            }
            player.sendMessage("§eBuildings: §f" + sb);
        }
    }

    private void cmdSpawn(Player player, String[] args) {
        Town town;
        if (args.length >= 2) {
            town = plugin.getTownManager().getTown(args[1]);
        } else {
            Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
            if (civ == null || civ.getCapital() == null) {
                player.sendMessage("§cYou are not in a civilization with a capital."); return;
            }
            town = plugin.getTownManager().getTown(civ.getCapital());
        }
        if (town == null || town.getSpawnLocation() == null) {
            player.sendMessage("§cTown not found or has no spawn location."); return;
        }
        player.teleport(town.getSpawnLocation());
        player.sendMessage("§aTeleported to §e" + town.getName() + "§a!");
    }

    private void cmdBuild(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUsage: /town build <structure>");
            player.sendMessage("§7Use /town structures to list available buildings.");
            return;
        }
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }

        Town town = plugin.getTownManager().getTownAtLocation(player.getLocation());
        if (town == null || !town.getCivName().equalsIgnoreCase(civ.getName())) {
            player.sendMessage("§cYou must be standing in your civilization's town to build."); return;
        }
        if (!town.isMayor(player.getUniqueId())) {
            player.sendMessage("§cOnly the town mayor can build structures."); return;
        }

        String structureId = args[1].toUpperCase();
        StructureManager.StructureDef def = plugin.getStructureManager().getStructureDef(structureId);
        if (def == null) { player.sendMessage("§cUnknown structure: §e" + args[1]); return; }

        if (def.getRequiredTech() != null && !civ.hasResearched(def.getRequiredTech())) {
            player.sendMessage("§cRequires technology: §e" + def.getRequiredTech()); return;
        }
        if (!civ.canAfford(def.getGoldCost())) {
            player.sendMessage("§cNot enough coins! Need §e" + def.getGoldCost()
                    + " §c| Treasury: §e" + String.format("%.1f", civ.getTreasury())); return;
        }

        Structure structure = plugin.getStructureManager().buildStructure(player, town, structureId, player.getLocation());
        if (structure != null) {
            player.sendMessage("§a[CivCraft] §e" + def.getDisplayName() + " §abuilt in §e" + town.getName() + "§a!");
        } else {
            player.sendMessage("§cCould not build structure here (max limit reached or requirements not met).");
        }
    }

    private void cmdStructures(Player player) {
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        player.sendMessage("§6=== Available Structures ===");
        for (StructureManager.StructureDef def : plugin.getStructureManager().getStructureDefs().values()) {
            boolean unlocked = def.getRequiredTech() == null
                    || (civ != null && civ.hasResearched(def.getRequiredTech()));
            String status = unlocked ? "§a✓" : "§8✗";
            String techStr = def.getRequiredTech() != null ? " §7[" + def.getRequiredTech() + "]" : "";
            player.sendMessage(status + " §e" + def.getId()
                    + " §f- " + def.getDisplayName()
                    + " §7(§6" + def.getGoldCost() + " coins§7)" + techStr);
        }
    }

    private void cmdSetControl(Player player) {
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        Town town = plugin.getTownManager().getTownByMayor(player.getUniqueId());
        if (town == null) { player.sendMessage("§cYou must be the mayor of a town."); return; }
        if (!town.getCivName().equalsIgnoreCase(civ.getName())) {
            player.sendMessage("§cThis is not your civilization's town."); return;
        }
        plugin.getWarManager().registerControlBlock(town, player.getLocation());
        player.getLocation().getBlock().setType(org.bukkit.Material.BEACON);
        player.sendMessage("§a[CivCraft] Control block placed at your location! This is your town's capture point.");
    }

    private void cmdList(Player player) {
        player.sendMessage("§6=== Towns (" + plugin.getTownManager().getAllTowns().size() + ") ===");
        for (Town town : plugin.getTownManager().getAllTowns()) {
            player.sendMessage("§e" + town.getName()
                    + " §7[§f" + town.getCivName() + "§7]"
                    + " | Citizens: " + town.getCitizens().size()
                    + " | Chunks: " + town.getClaimedChunks().size()
                    + (town.isCapital() ? " §6★Capital" : ""));
        }
        if (plugin.getTownManager().getAllTowns().isEmpty()) player.sendMessage("§7No towns yet.");
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6=== CivCraft - Town Commands ===");
        player.sendMessage("§e/town found <name> §7- Found a new town");
        player.sendMessage("§e/town claim §7- Claim the current chunk");
        player.sendMessage("§e/town unclaim §7- Unclaim the current chunk");
        player.sendMessage("§e/town info [name] §7- View town info");
        player.sendMessage("§e/town spawn [name] §7- Teleport to town spawn");
        player.sendMessage("§e/town build <structure> §7- Build a structure");
        player.sendMessage("§e/town structures §7- List available structures");
        player.sendMessage("§e/town setcontrol §7- Set your town's control block (for war)");
        player.sendMessage("§e/town list §7- List all towns");
    }
}
