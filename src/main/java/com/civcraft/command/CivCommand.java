package com.civcraft.command;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.Civilization;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CivCommand implements CommandExecutor {
    private final CivCraftPlugin plugin;

    public CivCommand(CivCraftPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }
        if (args.length == 0) { sendHelp(player); return true; }

        switch (args[0].toLowerCase()) {
            case "create" -> cmdCreate(player, args);
            case "disband" -> cmdDisband(player);
            case "info" -> cmdInfo(player, args);
            case "invite" -> cmdInvite(player, args);
            case "kick" -> cmdKick(player, args);
            case "leave" -> cmdLeave(player);
            case "list" -> cmdList(player);
            case "deposit" -> cmdDeposit(player, args);
            default -> sendHelp(player);
        }
        return true;
    }

    private void cmdCreate(Player player, String[] args) {
        if (args.length < 2) { player.sendMessage("§cUsage: /civ create <name>"); return; }
        if (plugin.getCivManager().isInCiv(player.getUniqueId())) {
            player.sendMessage("§cYou are already in a civilization."); return;
        }
        String name = args[1];
        if (name.length() < 3 || name.length() > 32) {
            player.sendMessage("§cCivilization name must be 3-32 characters."); return;
        }
        if (plugin.getCivManager().createCiv(player, name)) {
            player.sendMessage("§a[CivCraft] You have founded the civilization: §e" + name);
            plugin.getServer().broadcastMessage("§6[CivCraft] §eA new civilization has been founded: §f" + name);
        } else {
            player.sendMessage("§cA civilization with that name already exists.");
        }
    }

    private void cmdDisband(Player player) {
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        if (!civ.isLeader(player.getUniqueId())) {
            player.sendMessage("§cOnly the civilization leader can disband it."); return;
        }
        plugin.getCivManager().disbandCiv(civ.getName());
        player.sendMessage("§a[CivCraft] Your civilization has been disbanded.");
    }

    private void cmdInfo(Player player, String[] args) {
        Civilization civ;
        if (args.length >= 2) {
            civ = plugin.getCivManager().getCiv(args[1]);
            if (civ == null) { player.sendMessage("§cCivilization not found."); return; }
        } else {
            civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
            if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        }
        player.sendMessage("§6=== " + civ.getName() + " ===");
        player.sendMessage("§eLeader: §f" + Bukkit.getOfflinePlayer(civ.getLeader()).getName());
        player.sendMessage("§eMembers: §f" + civ.getMembers().size());
        player.sendMessage("§eTowns: §f" + civ.getTowns().size());
        player.sendMessage("§eTreasury: §f" + String.format("%.1f", civ.getTreasury()) + " coins");
        player.sendMessage("§eTechs Researched: §f" + civ.getResearchedTechs().size() + " / " + plugin.getTechManager().getTechnologies().size());
        player.sendMessage("§eScience/tick: §f" + civ.getSciencePerTick());
        if (civ.getCurrentResearch() != null) {
            var tech = plugin.getTechManager().getTech(civ.getCurrentResearch());
            if (tech != null)
                player.sendMessage("§eResearching: §f" + tech.getDisplayName()
                        + " §7(" + civ.getResearchProgress() + "/" + tech.getCost() + ")");
        }
        if (!civ.getWars().isEmpty()) {
            player.sendMessage("§cAt war with: §e" + String.join(", ", civ.getWars().keySet()));
        }
    }

    private void cmdInvite(Player player, String[] args) {
        if (args.length < 2) { player.sendMessage("§cUsage: /civ invite <player>"); return; }
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        if (!civ.isLeader(player.getUniqueId())) {
            player.sendMessage("§cOnly the leader can invite players."); return;
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) { player.sendMessage("§cPlayer not found or not online."); return; }
        if (plugin.getCivManager().isInCiv(target.getUniqueId())) {
            player.sendMessage("§cThat player is already in a civilization."); return;
        }
        if (plugin.getCivManager().addMember(civ.getName(), target)) {
            player.sendMessage("§a" + target.getName() + " has joined your civilization.");
            target.sendMessage("§aYou have been invited to and joined civilization: §e" + civ.getName());
        }
    }

    private void cmdKick(Player player, String[] args) {
        if (args.length < 2) { player.sendMessage("§cUsage: /civ kick <player>"); return; }
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        if (!civ.isLeader(player.getUniqueId())) {
            player.sendMessage("§cOnly the leader can kick players."); return;
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) { player.sendMessage("§cPlayer not found or not online."); return; }
        if (plugin.getCivManager().removeMember(civ.getName(), target.getUniqueId())) {
            player.sendMessage("§a" + target.getName() + " has been removed from your civilization.");
            target.sendMessage("§cYou have been kicked from civilization: §e" + civ.getName());
        } else {
            player.sendMessage("§cCannot kick this player (they may be the leader).");
        }
    }

    private void cmdLeave(Player player) {
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        if (civ.isLeader(player.getUniqueId())) {
            player.sendMessage("§cLeaders must disband the civ or transfer leadership first."); return;
        }
        if (plugin.getCivManager().removeMember(civ.getName(), player.getUniqueId())) {
            player.sendMessage("§aYou have left civilization: §e" + civ.getName());
        }
    }

    private void cmdList(Player player) {
        player.sendMessage("§6=== Civilizations (" + plugin.getCivManager().getAllCivs().size() + ") ===");
        for (Civilization civ : plugin.getCivManager().getAllCivs()) {
            player.sendMessage("§e" + civ.getName()
                    + " §7| Members: " + civ.getMembers().size()
                    + " | Towns: " + civ.getTowns().size()
                    + " | Techs: " + civ.getResearchedTechs().size());
        }
        if (plugin.getCivManager().getAllCivs().isEmpty()) {
            player.sendMessage("§7No civilizations yet.");
        }
    }

    private void cmdDeposit(Player player, String[] args) {
        if (args.length < 2) { player.sendMessage("§cUsage: /civ deposit <amount>"); return; }
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        try {
            double amount = Double.parseDouble(args[1]);
            if (amount <= 0) { player.sendMessage("§cAmount must be positive."); return; }
            civ.addToTreasury(amount);
            player.sendMessage("§aDeposited §e" + String.format("%.1f", amount) + " §acoins. Treasury: §e" + String.format("%.1f", civ.getTreasury()));
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid amount.");
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6=== CivCraft - Civilization Commands ===");
        player.sendMessage("§e/civ create <name> §7- Found a new civilization");
        player.sendMessage("§e/civ disband §7- Disband your civilization");
        player.sendMessage("§e/civ info [name] §7- View civilization info");
        player.sendMessage("§e/civ invite <player> §7- Invite a player to your civ");
        player.sendMessage("§e/civ kick <player> §7- Kick a player from your civ");
        player.sendMessage("§e/civ leave §7- Leave your civilization");
        player.sendMessage("§e/civ list §7- List all civilizations");
        player.sendMessage("§e/civ deposit <amount> §7- Deposit coins into treasury");
    }
}
