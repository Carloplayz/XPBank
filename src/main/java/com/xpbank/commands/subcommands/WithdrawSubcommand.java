package com.xpbank.commands.subcommands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.SubCommand;
import com.xpbank.utils.MessageUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class WithdrawSubcommand implements SubCommand {
    
    @Override
    public String getName() {
        return "withdraw";
    }

    @Override
    public String getDescription() {
        return "Withdraw XP from your bank";
    }

    @Override
    public String getSyntax() {
        return "/xpbank withdraw <amount> or /xpbank withdraw all";
    }

    @Override
    public String getPermission() {
        return "xpbank.withdraw";
    }

    @Override
    public void perform(@NotNull Player player, String[] args) {
        if (args.length != 2) {
            MessageUtils.sendError(player, "Usage: " + getSyntax());
            return;
        }

        int amount;
        if (args[1].equalsIgnoreCase("all")) {
            amount = XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXP(player);
        } else {
            try {
                amount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                MessageUtils.sendError(player, "Please specify a valid number or 'all'.");
                return;
            }
        }

        if (amount <= 0) {
            MessageUtils.sendError(player, "You must withdraw a positive amount of XP.");
            return;
        }

        int storedXP = XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXP(player);
        if (storedXP < amount) {
            MessageUtils.sendError(player, "You don't have enough XP in your bank! You currently have " + storedXP + " XP.");
            return;
        }

        boolean success = XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().withdrawXP(player, amount);
        if (!success) {
            MessageUtils.sendError(player, "Failed to withdraw XP.");
        }
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}