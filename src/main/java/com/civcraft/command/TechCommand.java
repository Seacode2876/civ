package com.civcraft.command;

import com.civcraft.CivCraftPlugin;
import com.civcraft.model.Civilization;
import com.civcraft.model.Technology;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TechCommand implements CommandExecutor {
    private final CivCraftPlugin plugin;

    public TechCommand(CivCraftPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }
        if (args.length == 0) { sendHelp(player); return true; }

        switch (args[0].toLowerCase()) {
            case "list" -> cmdList(player, args);
            case "research" -> cmdResearch(player, args);
            case "info" -> cmdInfo(player, args);
            case "status" -> cmdStatus(player);
            default -> sendHelp(player);
        }
        return true;
    }

    private void cmdList(Player player, String[] args) {
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        String filterEra = args.length >= 2 ? args[1].toUpperCase() : null;

        player.sendMessage("§6=== Technology Tree" + (filterEra != null ? " [" + filterEra + "]" : "") + " ===");
        for (Technology tech : plugin.getTechManager().getAllTechs()) {
            if (filterEra != null && !tech.getEra().name().equals(filterEra)) continue;

            String status;
            if (civ != null && civ.hasResearched(tech.getId())) {
                status = "§a[Done] ";
            } else if (civ != null && tech.getId().equals(civ.getCurrentResearch())) {
                status = "§e[...] ";
            } else if (civ != null && plugin.getTechManager().canResearch(civ, tech.getId())) {
                status = "§7[Avail]";
            } else {
                status = "§8[Locked]";
            }
            player.sendMessage(status + " §e" + tech.getId()
                    + " §f- " + tech.getDisplayName()
                    + " §7(" + tech.getCost() + " sci) [" + tech.getEra().getDisplayName() + "]");
        }
        player.sendMessage("§7Filter by era: ANCIENT, CLASSICAL, MEDIEVAL, RENAISSANCE, INDUSTRIAL");
    }

    private void cmdResearch(Player player, String[] args) {
        if (args.length < 2) { player.sendMessage("§cUsage: /tech research <id>"); return; }
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }
        if (!civ.isLeader(player.getUniqueId())) {
            player.sendMessage("§cOnly the civilization leader can start research."); return;
        }

        String techId = args[1].toLowerCase();
        Technology tech = plugin.getTechManager().getTech(techId);
        if (tech == null) { player.sendMessage("§cUnknown technology: §e" + args[1]); return; }

        if (civ.getCurrentResearch() != null) {
            player.sendMessage("§cAlready researching: §e" + civ.getCurrentResearch()
                    + "§c. Finish it first!"); return;
        }
        if (civ.hasResearched(techId)) {
            player.sendMessage("§cYou have already researched §e" + tech.getDisplayName() + "§c."); return;
        }
        if (!tech.getPrerequisites().isEmpty()) {
            for (String prereq : tech.getPrerequisites()) {
                if (!civ.hasResearched(prereq)) {
                    player.sendMessage("§cMissing prerequisite: §e" + prereq); return;
                }
            }
        }

        if (plugin.getTechManager().startResearch(civ, techId)) {
            player.sendMessage("§a[CivCraft] Started researching: §e" + tech.getDisplayName());
            player.sendMessage("§7Science/tick: §e" + civ.getSciencePerTick()
                    + " §7| Total cost: §e" + tech.getCost());
        }
    }

    private void cmdInfo(Player player, String[] args) {
        if (args.length < 2) { player.sendMessage("§cUsage: /tech info <id>"); return; }
        Technology tech = plugin.getTechManager().getTech(args[1].toLowerCase());
        if (tech == null) { player.sendMessage("§cUnknown technology: §e" + args[1]); return; }

        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        boolean researched = civ != null && civ.hasResearched(tech.getId());

        player.sendMessage("§6=== " + tech.getDisplayName() + " ===");
        player.sendMessage("§eID: §f" + tech.getId());
        player.sendMessage("§eEra: §f" + tech.getEra().getDisplayName());
        player.sendMessage("§eCost: §f" + tech.getCost() + " science");
        player.sendMessage("§eStatus: " + (researched ? "§aResearched" : "§7Not researched"));
        player.sendMessage("§eDescription: §f" + tech.getDescription());
        if (!tech.getPrerequisites().isEmpty())
            player.sendMessage("§ePrerequisites: §f" + String.join(", ", tech.getPrerequisites()));
        if (!tech.getUnlockedStructures().isEmpty())
            player.sendMessage("§eUnlocks Structures: §a" + String.join(", ", tech.getUnlockedStructures()));
        if (!tech.getUnlockedRecipes().isEmpty())
            player.sendMessage("§eUnlocks Recipes: §b" + String.join(", ", tech.getUnlockedRecipes()));
    }

    private void cmdStatus(Player player) {
        Civilization civ = plugin.getCivManager().getCivByPlayer(player.getUniqueId());
        if (civ == null) { player.sendMessage("§cYou are not in a civilization."); return; }

        int total = plugin.getTechManager().getTechnologies().size();
        int done = civ.getResearchedTechs().size();

        player.sendMessage("§6=== Research Status: §e" + civ.getName() + " §6===");
        player.sendMessage("§eScience per tick: §f" + civ.getSciencePerTick());
        player.sendMessage("§eTechs completed: §f" + done + "§7/§f" + total);

        if (civ.getCurrentResearch() != null) {
            Technology tech = plugin.getTechManager().getTech(civ.getCurrentResearch());
            if (tech != null) {
                int progress = civ.getResearchProgress();
                int cost = tech.getCost();
                int pct = (int) ((progress * 100.0) / cost);
                int ticksLeft = (cost - progress) / Math.max(1, civ.getSciencePerTick());
                player.sendMessage("§eResearching: §f" + tech.getDisplayName()
                        + " §7(" + pct + "% | " + progress + "/" + cost + ")");
                player.sendMessage("§eTicks remaining: §f~" + ticksLeft);
            }
        } else {
            player.sendMessage("§7Not currently researching. Use §e/tech research <id>§7 to start.");
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6=== CivCraft - Technology Commands ===");
        player.sendMessage("§e/tech list [era] §7- List all technologies");
        player.sendMessage("§e/tech research <id> §7- Start researching a technology");
        player.sendMessage("§e/tech info <id> §7- View technology details");
        player.sendMessage("§e/tech status §7- View your civilization's research status");
    }
}
