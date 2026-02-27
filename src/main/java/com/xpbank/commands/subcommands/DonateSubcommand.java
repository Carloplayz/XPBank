package com.xpbank.commands.subcommands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.SubCommand;
import com.xpbank.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class DonateSubcommand implements SubCommand {

    @Override
    public String getName() {
        return "donate";
    }

    @Override
    public String getDescription() {
        return "Donate XP from your bank to another player's bank";
    }

    @Override
    public String getSyntax() {
        return "/xpbank donate <player> <amount>";
    }

    @Override
    public String getPermission() {
        return "xpbank.donate";
    }

    @Override
    public void perform(@NotNull Player player, String[] args) {
        if (args.length != 3) {
            MessageUtils.sendError(player, "Usage: " + getSyntax());
            return;
        }

        String targetName = args[1];
        if (player.getName().equalsIgnoreCase(targetName)) {
            MessageUtils.sendError(player, "You cannot donate to yourself.");
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayerIfCached(targetName);
        if (target == null) {
            Player onlineTarget = Bukkit.getPlayerExact(targetName);
            if (onlineTarget != null) {
                target = onlineTarget;
            } else {
                target = Bukkit.getOfflinePlayer(targetName);
                if (!target.hasPlayedBefore() && !target.isOnline()) {
                    MessageUtils.sendError(player, MessageUtils.getMessage("admin.player-not-found"));
                    return;
                }
            }
        }

        final OfflinePlayer finalTarget = target;
        final String finalTargetName = finalTarget.getName() != null ? finalTarget.getName() : targetName;

        int amount;
        try {
            amount = Integer.parseInt(args[2]);
            if (amount <= 0)
                throw new NumberFormatException();
        } catch (NumberFormatException e) {
            MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
            return;
        }

        int minTx = XPBankPlugin.getPlugin(XPBankPlugin.class).getConfig().getInt("settings.minimum-transaction", 100);
        if (amount < minTx) {
            MessageUtils.sendError(player, "The minimum amount for donating XP is " + minTx + ".");
            return;
        }

        // Deduct from sender
        XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getPlayerXPData()
                .hasStoredXPAsync(player.getUniqueId(), amount).thenCompose(hasEnough -> {
                    if (!hasEnough) {
                        org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                            MessageUtils.sendError(player, MessageUtils.getMessage("donate-fail-not-enough"));
                        });
                        return java.util.concurrent.CompletableFuture.completedFuture(false);
                    }

                    return XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getPlayerXPData()
                            .removeStoredXPAsync(player.getUniqueId(), amount).thenCompose(success -> {
                                if (success) {
                                    boolean taxEnabled = XPBankPlugin.getPlugin(XPBankPlugin.class).getConfig()
                                            .getBoolean("taxes.donate-enabled", false);
                                    double taxPercentage = XPBankPlugin.getPlugin(XPBankPlugin.class).getConfig()
                                            .getDouble("taxes.donate-percentage", 0.0);
                                    int taxAmount = taxEnabled ? (int) (amount * taxPercentage) : 0;
                                    int netDonate = amount - taxAmount;

                                    // Add to receiver
                                    return XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getPlayerXPData()
                                            .addStoredXPAsync(finalTarget.getUniqueId(), netDonate).thenApply(v -> {
                                                org.bukkit.Bukkit.getScheduler()
                                                        .runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                                                            if (taxAmount > 0) {
                                                                String msg = MessageUtils
                                                                        .getMessage("donate-success-taxed")
                                                                        .replace("{target}", finalTargetName)
                                                                        .replace("{amount}", String.valueOf(netDonate))
                                                                        .replace("{tax}", String.valueOf(taxAmount));
                                                                MessageUtils.sendSuccess(player, msg);
                                                            } else {
                                                                String msg = MessageUtils.getMessage("donate-success")
                                                                        .replace("{target}", finalTargetName)
                                                                        .replace("{amount}", String.valueOf(amount));
                                                                MessageUtils.sendSuccess(player, msg);
                                                            }

                                                            if (finalTarget.isOnline()
                                                                    && finalTarget.getPlayer() != null) {
                                                                String msg = MessageUtils.getMessage("donate-received")
                                                                        .replace("{sender}", player.getName())
                                                                        .replace("{amount}", String.valueOf(netDonate));
                                                                MessageUtils.sendInfo(finalTarget.getPlayer(), msg);
                                                            }
                                                        });
                                                return true;
                                            });
                                }
                                return java.util.concurrent.CompletableFuture.completedFuture(false);
                            });
                }).exceptionally(ex -> {
                    org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                        MessageUtils.sendError(player, "Failed to donate XP due to an error.");
                    });
                    return false;
                });
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}
