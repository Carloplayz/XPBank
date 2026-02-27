package com.xpbank.commands.subcommands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.SubCommand;
import com.xpbank.utils.MessageUtils;
import com.xpbank.utils.XPUtils;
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
        return "/xpbank withdraw <amount> <points|levels> or /xpbank withdraw all";
    }

    @Override
    public String getPermission() {
        return "xpbank.withdraw";
    }

    @Override
    public void perform(@NotNull Player player, String[] args) {
        if (args.length < 2 || args.length > 3) {
            MessageUtils.sendError(player, "Usage: " + getSyntax());
            return;
        }

        if (args[1].equalsIgnoreCase("all")) {
            XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXPAsync(player).thenAccept(stored -> {
                if (stored <= 0) {
                    org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                        String msg = MessageUtils.getMessage("withdraw-fail-not-enough")
                                .replace("{total}", String.valueOf(stored));
                        MessageUtils.sendError(player, msg);
                    });
                    return;
                }
                XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().withdrawXP(player, stored);
            });
            return;
        } else {
            if (args.length != 3) {
                MessageUtils.sendError(player, "Usage: " + getSyntax());
                return;
            }

            String mode = args[2].toLowerCase();
            if (mode.equals("levels") || mode.equals("level")) {
                try {
                    int levelsToWithdraw = Integer.parseInt(args[1]);

                    if (levelsToWithdraw <= 0) {
                        MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                        return;
                    }

                    int currentTotalXP = XPUtils.getCurrentExp(player);
                    int currentLevel = player.getLevel();
                    int targetLevel = currentLevel + levelsToWithdraw;
                    long targetTotalXP = XPUtils.getExpAtLevel(targetLevel);

                    int amountNeeded = (int) (targetTotalXP - currentTotalXP);

                    if (amountNeeded <= 0) {
                        MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                        return;
                    }

                    XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().withdrawXP(player, amountNeeded);
                    return;

                } catch (NumberFormatException e) {
                    MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                    return;
                }
            } else if (mode.equals("points") || mode.equals("point")) {
                try {
                    int amount = Integer.parseInt(args[1]);
                    if (amount <= 0) {
                        MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                        return;
                    }
                    XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().withdrawXP(player, amount);
                    return;
                } catch (NumberFormatException e) {
                    MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                    return;
                }
            } else {
                MessageUtils.sendError(player, "Please specify either 'points' or 'levels'.");
                return;
            }
        }
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}