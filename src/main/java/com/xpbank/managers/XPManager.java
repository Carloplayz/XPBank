package com.xpbank.managers;

import com.xpbank.XPBankPlugin;
import com.xpbank.data.PlayerXPData;
import com.xpbank.database.DatabaseManager;
import com.xpbank.utils.MessageUtils;
import com.xpbank.utils.XPUtils;
import org.bukkit.entity.Player;

public class XPManager {

    private final XPBankPlugin plugin;
    private final PlayerXPData playerXPData;
    private final DatabaseManager databaseManager;

    public XPManager(XPBankPlugin plugin) {
        this.plugin = plugin;
        this.databaseManager = new DatabaseManager(plugin);
        this.playerXPData = new PlayerXPData(databaseManager);
    }

    /**
     * Deposits a player's current XP into the bank
     * 
     * @param player The player whose XP to deposit
     * @param amount The amount of XP to deposit
     * @return CompletableFuture resolving to true if successful, false otherwise
     */
    public java.util.concurrent.CompletableFuture<Boolean> depositXP(Player player, int amount) {
        int minTx = plugin.getConfig().getInt("settings.minimum-transaction", 100);
        if (amount < minTx) {
            MessageUtils.sendError(player, "The minimum amount for depositing XP is " + minTx + ".");
            return java.util.concurrent.CompletableFuture.completedFuture(false);
        }

        int currentXP = XPUtils.getCurrentExp(player);

        if (currentXP < amount) {
            String msg = MessageUtils.getMessage("deposit-fail-not-enough-xp")
                    .replace("{xp}", String.valueOf(currentXP));
            MessageUtils.sendError(player, msg);
            return java.util.concurrent.CompletableFuture.completedFuture(false);
        }

        // Handle tax deduction
        boolean taxEnabled = plugin.getConfig().getBoolean("taxes.deposit-enabled", false);
        double taxPercentage = plugin.getConfig().getDouble("taxes.deposit-percentage", 0.0);
        int taxAmount = taxEnabled ? (int) (amount * taxPercentage) : 0;
        final int netDeposit = amount - taxAmount;

        // Remove XP from player synchronously safely
        XPUtils.setTotalExperience(player, currentXP - amount);

        return playerXPData.addStoredXPAsync(player.getUniqueId(), netDeposit).thenCompose(v -> {
            return playerXPData.getStoredXPAsync(player.getUniqueId());
        }).thenApply(totalStored -> {
            org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                if (taxAmount > 0) {
                    String msg = MessageUtils.getMessage("deposit-success-taxed")
                            .replace("{amount}", String.valueOf(netDeposit))
                            .replace("{tax}", String.valueOf(taxAmount))
                            .replace("{total}", String.valueOf(totalStored));
                    MessageUtils.sendSuccess(player, msg);
                } else {
                    String msg = MessageUtils.getMessage("deposit-success")
                            .replace("{amount}", String.valueOf(netDeposit))
                            .replace("{total}", String.valueOf(totalStored));
                    MessageUtils.sendSuccess(player, msg);
                }
            });
            return true;
        }).exceptionally(ex -> {
            org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                player.giveExp(amount); // refund
                MessageUtils.sendError(player, MessageUtils.getMessage("deposit-fail"));
            });
            return false;
        });
    }

    /**
     * Withdraws XP from the bank to the player
     * 
     * @param player The player to give XP to
     * @param amount The amount of XP to withdraw
     * @return CompletableFuture resolving to true if successful, false otherwise
     */
    public java.util.concurrent.CompletableFuture<Boolean> withdrawXP(Player player, int amount) {
        int minTx = plugin.getConfig().getInt("settings.minimum-transaction", 100);
        if (amount < minTx) {
            MessageUtils.sendError(player, "The minimum amount for withdrawing XP is " + minTx + ".");
            return java.util.concurrent.CompletableFuture.completedFuture(false);
        }

        return playerXPData.hasStoredXPAsync(player.getUniqueId(), amount).thenCompose(hasEnough -> {
            if (!hasEnough) {
                return playerXPData.getStoredXPAsync(player.getUniqueId()).thenApply(total -> {
                    org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                        String msg = MessageUtils.getMessage("withdraw-fail-not-enough")
                                .replace("{total}", String.valueOf(total));
                        MessageUtils.sendError(player, msg);
                    });
                    return false;
                });
            }

            return playerXPData.removeStoredXPAsync(player.getUniqueId(), amount).thenCompose(success -> {
                if (success) {
                    return playerXPData.getStoredXPAsync(player.getUniqueId()).thenApply(total -> {
                        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                            boolean taxEnabled = plugin.getConfig().getBoolean("taxes.withdraw-enabled", false);
                            double taxPercentage = plugin.getConfig().getDouble("taxes.withdraw-percentage", 0.0);
                            int taxAmount = taxEnabled ? (int) (amount * taxPercentage) : 0;
                            final int netWithdraw = amount - taxAmount;

                            player.giveExp(netWithdraw);

                            if (taxAmount > 0) {
                                String msg = MessageUtils.getMessage("withdraw-success-taxed")
                                        .replace("{amount}", String.valueOf(netWithdraw))
                                        .replace("{tax}", String.valueOf(taxAmount))
                                        .replace("{total}", String.valueOf(total));
                                MessageUtils.sendSuccess(player, msg);
                            } else {
                                String msg = MessageUtils.getMessage("withdraw-success")
                                        .replace("{amount}", String.valueOf(netWithdraw))
                                        .replace("{total}", String.valueOf(total));
                                MessageUtils.sendSuccess(player, msg);
                            }
                        });
                        return true;
                    });
                } else {
                    return java.util.concurrent.CompletableFuture.completedFuture(false);
                }
            });
        }).exceptionally(ex -> {
            org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                MessageUtils.sendError(player, MessageUtils.getMessage("withdraw-fail"));
            });
            return false;
        });
    }

    /**
     * Gets the amount of XP stored for a player synchronously
     * 
     * @param player The player to check
     * @return The amount of XP stored
     */
    public int getStoredXP(Player player) {
        return playerXPData.getStoredXP(player.getUniqueId());
    }

    /**
     * Gets the amount of XP stored for a player asynchronously
     * 
     * @param player The player to check
     * @return The amount of XP stored as a future
     */
    public java.util.concurrent.CompletableFuture<Integer> getStoredXPAsync(Player player) {
        return playerXPData.getStoredXPAsync(player.getUniqueId());
    }

    public PlayerXPData getPlayerXPData() {
        return playerXPData;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public void close() {
        if (databaseManager != null) {
            databaseManager.close();
        }
    }
}