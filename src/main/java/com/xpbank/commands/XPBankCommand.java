package com.xpbank.commands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.subcommands.DepositSubcommand;
import com.xpbank.commands.subcommands.RepairSubcommand;
import com.xpbank.commands.subcommands.StatusSubcommand;
import com.xpbank.commands.subcommands.WithdrawSubcommand;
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

public class XPBankCommand implements CommandExecutor, TabCompleter {

    private final XPBankPlugin plugin;
    private final Map<String, SubCommand> subCommands;

    public XPBankCommand(XPBankPlugin plugin) {
        this.plugin = plugin;
        this.subCommands = new HashMap<>();

        // Register subcommands
        registerSubCommand(new StatusSubcommand());
        registerSubCommand(new DepositSubcommand());
        registerSubCommand(new WithdrawSubcommand());
        registerSubCommand(new RepairSubcommand());
    }

    private void registerSubCommand(SubCommand subCommand) {
        subCommands.put(subCommand.getName(), subCommand);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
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
                subCommand.perform(player, args);
            } else {
                player.sendMessage("You don't have permission to use this command.");
            }
        } else if (subCommandName.equals("help")) {
            sendHelpMessage(player);
        } else {
            player.sendMessage("Unknown command. Use /xpbank help for available commands.");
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
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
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
                if (subCommand.getName().equals("deposit") || subCommand.getName().equals("withdraw")) {
                    // For tab completion, we return "all" as an option
                    // The user would type "all" but the syntax is "<amount> or all"
                    return Arrays.asList("all");
                }
            }
        }

        return Arrays.asList();
    }
}