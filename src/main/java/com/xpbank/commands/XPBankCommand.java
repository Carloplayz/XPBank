package com.xpbank.commands;

import com.xpbank.XPBankPlugin;

import com.xpbank.commands.subcommands.AdminSubcommand;
import com.xpbank.commands.subcommands.DepositSubcommand;
import com.xpbank.commands.subcommands.DonateSubcommand;
import com.xpbank.commands.subcommands.DropSubcommand;
import com.xpbank.commands.subcommands.StatusSubcommand;
import com.xpbank.commands.subcommands.TopSubcommand;
import com.xpbank.commands.subcommands.WithdrawSubcommand;
import com.xpbank.utils.MessageUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class XPBankCommand implements CommandExecutor, TabCompleter {

    private final XPBankPlugin plugin;
    private final Map<String, SubCommand> subCommands;
    private final Map<UUID, Long> cooldowns;

    public XPBankCommand(XPBankPlugin plugin) {
        this.plugin = plugin;
        this.subCommands = new HashMap<>();
        this.cooldowns = new HashMap<>();

        // Register subcommands
        registerSubCommand(new StatusSubcommand());
        registerSubCommand(new DepositSubcommand());
        registerSubCommand(new WithdrawSubcommand());
        registerSubCommand(new DropSubcommand());
        registerSubCommand(new DonateSubcommand());
        registerSubCommand(new TopSubcommand());
        registerSubCommand(new AdminSubcommand());
    }

    private void registerSubCommand(SubCommand subCommand) {
        subCommands.put(subCommand.getName(), subCommand);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
            String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtils.sendError(sender, MessageUtils.getMessage("only-players"));
            return true;
        }

        if (!sender.hasPermission("xpbank.use")) {
            MessageUtils.sendError(sender, MessageUtils.getMessage("no-permission"));
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            sendHelpMessage(player);
            return true;
        }

        String subCommandName = args[0].toLowerCase();
        SubCommand subCommand = subCommands.get(subCommandName);

        if (subCommand != null) {
            if (subCommand.hasPermission(sender)) {

                // Handle cooldowns (Admins bypass)
                if (!player.hasPermission("xpbank.admin")) {
                    int cooldownTime = plugin.getConfig().getInt("settings.cooldown-seconds", 10);
                    if (cooldownTime > 0) {
                        long currentTime = System.currentTimeMillis();
                        if (cooldowns.containsKey(player.getUniqueId())) {
                            long lastUsage = cooldowns.get(player.getUniqueId());
                            long timeLeft = ((lastUsage + (cooldownTime * 1000L)) - currentTime) / 1000L;
                            if (timeLeft > 0) {
                                MessageUtils.sendError(player,
                                        "You must wait " + timeLeft + " seconds before using another command.");
                                return true;
                            }
                        }
                        cooldowns.put(player.getUniqueId(), currentTime);
                    }
                }

                subCommand.perform(player, args);
            } else {
                MessageUtils.sendError(player, MessageUtils.getMessage("no-permission"));
            }
        } else if (subCommandName.equals("help")) {
            sendHelpMessage(player);
        } else {
            MessageUtils.sendError(player, MessageUtils.getMessage("unknown-command"));
        }

        return true;
    }

    private void sendHelpMessage(Player player) {
        player.sendMessage("§6--- XP Bank Help ---");
        for (SubCommand subCommand : subCommands.values()) {
            if (player.hasPermission(subCommand.getPermission())) {
                player.sendMessage("§e" + subCommand.getSyntax() + " §f- " + subCommand.getDescription());
            }
        }
        player.sendMessage("§e/xpbank help §f- Show this help message");
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
            @NotNull String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();

            for (String subCommandName : subCommands.keySet()) {
                if (subCommandName.toLowerCase().startsWith(args[0].toLowerCase()) &&
                        sender.hasPermission(subCommands.get(subCommandName).getPermission())) {
                    completions.add(subCommandName);
                }
            }

            completions.add("help");
            return completions;
        } else if (args.length == 2) {
            String subCommandName = args[0].toLowerCase();
            SubCommand subCommand = subCommands.get(subCommandName);

            if (subCommand != null) {
                if (subCommand.getName().equals("deposit") || subCommand.getName().equals("withdraw")
                        || subCommand.getName().equals("drop")) {
                    return Arrays.asList("all");
                } else if (subCommand.getName().equals("admin")) {
                    return Arrays.asList("add", "remove", "set", "check");
                } else if (subCommand.getName().equals("donate")) {
                    return null; // suggest players
                }
            }
        } else if (args.length == 3) {
            String subCommandName = args[0].toLowerCase();
            if (subCommandName.equals("deposit") || subCommandName.equals("withdraw")) {
                if (!args[1].equalsIgnoreCase("all")) {
                    return Arrays.asList("points", "levels");
                }
            } else if (subCommandName.equals("admin")) {
                // Return null to let Bukkit auto-complete online player names
                return null;
            }
        }

        return Arrays.asList();
    }
}