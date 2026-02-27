package com.xpbank.commands.subcommands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.SubCommand;
import com.xpbank.utils.MessageUtils;
import com.xpbank.utils.XPUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class DropSubcommand implements SubCommand {

    @Override
    public String getName() {
        return "drop";
    }

    @Override
    public String getDescription() {
        return "Drop XP as orbs on the ground";
    }

    @Override
    public String getSyntax() {
        return "/xpbank drop <amount> or /xpbank drop all";
    }

    @Override
    public String getPermission() {
        return "xpbank.drop";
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
                MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                return;
            }
        }

        if (amount <= 0) {
            MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
            return;
        }

        int minTx = XPBankPlugin.getPlugin(XPBankPlugin.class).getConfig().getInt("settings.minimum-transaction", 100);
        if (amount < minTx) {
            MessageUtils.sendError(player, "The minimum amount for dropping XP is " + minTx + ".");
            return;
        }

        int currentXP = XPUtils.getCurrentExp(player);

        boolean taxEnabled = XPBankPlugin.getPlugin(XPBankPlugin.class).getConfig().getBoolean("taxes.drop-enabled",
                false);
        double taxPercentage = XPBankPlugin.getPlugin(XPBankPlugin.class).getConfig().getDouble("taxes.drop-percentage",
                0.0);
        int taxAmount = taxEnabled ? (int) (amount * taxPercentage) : 0;
        int totalCost = amount + taxAmount;

        if (currentXP < totalCost) {
            String msg = MessageUtils.getMessage("drop-not-enough-xp")
                    .replace("{total}", String.valueOf(currentXP));
            MessageUtils.sendError(player, msg);
            return;
        }

        // Deduct the total cost (amount + tax) natively from player's base XP
        XPUtils.setTotalExperience(player, currentXP - totalCost);

        // Spawn XP orb
        ExperienceOrb orb = player.getWorld().spawn(player.getLocation(), ExperienceOrb.class);
        orb.setExperience(amount);

        if (taxAmount > 0) {
            String msg = MessageUtils.getMessage("drop-success-taxed")
                    .replace("{amount}", String.valueOf(amount))
                    .replace("{tax}", String.valueOf(taxAmount));
            MessageUtils.sendSuccess(player, msg);
        } else {
            String msg = MessageUtils.getMessage("drop-success")
                    .replace("{amount}", String.valueOf(amount));
            MessageUtils.sendSuccess(player, msg);
        }
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}
