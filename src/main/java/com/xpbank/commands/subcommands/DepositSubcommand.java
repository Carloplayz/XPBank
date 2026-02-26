package com.xpbank.commands.subcommands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.SubCommand;
import com.xpbank.utils.MessageUtils;
import com.xpbank.utils.XPUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class DepositSubcommand implements SubCommand {
    
    @Override
    public String getName() {
        return "deposit";
    }

    @Override
    public String getDescription() {
        return "Deposit XP into your bank";
    }

    @Override
    public String getSyntax() {
        return "/xpbank deposit <amount> or /xpbank deposit all";
    }

    @Override
    public String getPermission() {
        return "xpbank.deposit";
    }

    @Override
    public void perform(@NotNull Player player, String[] args) {
        if (args.length != 2) {
            MessageUtils.sendError(player, "Usage: " + getSyntax());
            return;
        }

        int amount;
        if (args[1].equalsIgnoreCase("all")) {
            amount = XPUtils.getCurrentExp(player);
        } else {
            try {
                amount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                MessageUtils.sendError(player, "Please specify a valid number or 'all'.");
                return;
            }
        }

        if (amount <= 0) {
            MessageUtils.sendError(player, "You must deposit a positive amount of XP.");
            return;
        }

        if (XPUtils.getCurrentExp(player) < amount) {
            MessageUtils.sendError(player, "You don't have enough XP! You currently have " + XPUtils.getCurrentExp(player) + " XP.");
            return;
        }

        boolean success = XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().depositXP(player, amount);
        if (!success) {
            MessageUtils.sendError(player, "Failed to deposit XP.");
        }
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}