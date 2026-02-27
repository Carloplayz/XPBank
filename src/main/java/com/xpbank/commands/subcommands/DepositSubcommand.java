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
        return "/xpbank deposit <amount> <points|levels> or /xpbank deposit all";
    }

    @Override
    public String getPermission() {
        return "xpbank.deposit";
    }

    @Override
    public void perform(@NotNull Player player, String[] args) {
        if (args.length < 2 || args.length > 3) {
            MessageUtils.sendError(player, "Usage: " + getSyntax());
            return;
        }

        int amount;
        if (args[1].equalsIgnoreCase("all")) {
            amount = XPUtils.getCurrentExp(player);
        } else {
            if (args.length != 3) {
                MessageUtils.sendError(player, "Usage: " + getSyntax());
                return;
            }

            String mode = args[2].toLowerCase();
            if (mode.equals("levels") || mode.equals("level")) {
                try {
                    int levelsToDeposit = Integer.parseInt(args[1]);

                    if (levelsToDeposit <= 0) {
                        MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                        return;
                    }

                    if (player.getLevel() < levelsToDeposit) {
                        MessageUtils.sendError(player,
                                "You don't have enough levels! You only have " + player.getLevel() + " levels.");
                        return;
                    }

                    int currentTotalXP = XPUtils.getCurrentExp(player);
                    int currentLevel = player.getLevel();
                    int targetLevel = currentLevel - levelsToDeposit;

                    long targetXP = XPUtils.getExpAtLevel(targetLevel);
                    amount = (int) (currentTotalXP - targetXP);

                } catch (NumberFormatException e) {
                    MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                    return;
                }
            } else if (mode.equals("points") || mode.equals("point")) {
                try {
                    amount = Integer.parseInt(args[1]);
                } catch (NumberFormatException e) {
                    MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                    return;
                }
            } else {
                MessageUtils.sendError(player, "Please specify either 'points' or 'levels'.");
                return;
            }
        }

        if (amount <= 0) {
            MessageUtils.sendError(player, "You must deposit a positive amount of XP.");
            return;
        }

        if (XPUtils.getCurrentExp(player) < amount) {
            MessageUtils.sendError(player,
                    "You don't have enough XP! You currently have " + XPUtils.getCurrentExp(player) + " XP.");
            return;
        }

        // The XPManager now handles error/success messages for deposit natively
        XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().depositXP(player, amount);
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}