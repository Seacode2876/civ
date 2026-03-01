package com.civcraft.command;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.Civilization;
import com.civcraft.model.War;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WarCommand implements CommandExecutor {
    private final CivCraftPlugin plugin;

    public WarCommand(CivCraftPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }
        if (args.length == 0) { sendHelp(player); return true; }

        switch (args[0].toLowerCase()) {
            case "declare" -> cmdDeclare(player, args);
            case "peace" -> cmdPeace(player, args);
            case "list" -> cmdList(player);
            case "status" -> cmdStatus(player);
            default -> sendHelp(player);
        }
        return true;
    }

    private void cmdDeclare(Player player, String[] args) {
        if (args.length < 2) { player.sendMessage("§cUsage: /war declare <civ>"); return; }
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        if (!civ.isLeader(player.getUniqueId())) {
            player.sendMessage("§cOnly the civilization leader can declare war."); return;
        }

        String targetName = args[1];
        Civilization target = plugin.getCivManager().getCiv(targetName);
        if (target == null) { player.sendMessage("§cCivilization not found: §e" + targetName); return; }
        if (target.getName().equalsIgnoreCase(civ.getName())) {
            player.sendMessage("§cYou cannot declare war on yourself."); return;
        }
        if (civ.isAtWarWith(target.getName())) {
            player.sendMessage("§cYou are already at war with §e" + target.getName() + "§c."); return;
        }

        plugin.getWarManager().declareWar(civ.getName(), target.getName());
    }

    private void cmdPeace(Player player, String[] args) {
        if (args.length < 2) { player.sendMessage("§cUsage: /war peace <civ>"); return; }
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        if (!civ.isLeader(player.getUniqueId())) {
            player.sendMessage("§cOnly the civilization leader can propose peace."); return;
        }
        String targetName = args[1];
        if (!civ.isAtWarWith(targetName)) {
            player.sendMessage("§cYou are not at war with §e" + targetName + "§c."); return;
        }
        plugin.getWarManager().proposePeace(civ.getName(), targetName);
    }

    private void cmdList(Player player) {
        player.sendMessage("§6=== Active Wars ===");
        long count = 0;
        for (War war : plugin.getWarManager().getAllWars()) {
            if (!war.isActive()) continue;
            player.sendMessage("§c⚔ §e" + war.getAttackerCiv()
                    + " §cvs §e" + war.getDefenderCiv()
                    + " §7| Attacker: " + war.getAttackerScore()
                    + " pts | Defender: " + war.getDefenderScore() + " pts");
            count++;
        }
        if (count == 0) player.sendMessage("§7No active wars. The world is at peace.");
    }

    private void cmdStatus(Player player) {
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }

        player.sendMessage("§6=== War Status: §e" + civ.getName() + " §6===");
        if (civ.getWars().isEmpty()) {
            player.sendMessage("§aYour civilization is at peace.");
        } else {
            for (String enemy : civ.getWars().keySet()) {
                player.sendMessage("§c⚔ At war with: §e" + enemy);
                // Show score if war exists
                plugin.getWarManager().getAllWars().stream()
                        .filter(w -> w.isActive() && w.involves(civ.getName()) && w.involves(enemy))
                        .findFirst()
                        .ifPresent(w -> {
                            boolean isAttacker = w.getAttackerCiv().equalsIgnoreCase(civ.getName());
                            player.sendMessage("  §7Your score: §f" + (isAttacker ? w.getAttackerScore() : w.getDefenderScore())
                                    + " §7| Enemy score: §f" + (isAttacker ? w.getDefenderScore() : w.getAttackerScore()));
                        });
            }
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6=== CivCraft - War Commands ===");
        player.sendMessage("§e/war declare <civ> §7- Declare war on a civilization");
        player.sendMessage("§e/war peace <civ> §7- Propose peace to a civilization");
        player.sendMessage("§e/war list §7- List all active wars");
        player.sendMessage("§e/war status §7- View your civilization's war status");
    }
}
