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
     * @param player The player whose XP to deposit
     * @param amount The amount of XP to deposit
     * @return true if successful, false otherwise
     */
    public boolean depositXP(Player player, int amount) {
        int currentXP = XPUtils.getCurrentExp(player);

        if (currentXP < amount) {
            MessageUtils.sendError(player, "You don't have enough XP! You currently have " + currentXP + " XP.");
            return false;
        }

        // Remove XP from player using giveExp with negative amount
        player.giveExp(-amount);

        // Add XP to storage
        playerXPData.addStoredXP(player.getUniqueId(), amount);

        MessageUtils.sendSuccess(player, "Successfully deposited " + amount + " XP. You now have " +
                                playerXPData.getStoredXP(player.getUniqueId()) + " XP in your bank.");
        return true;
    }

    /**
     * Withdraws XP from the bank to the player
     * @param player The player to give XP to
     * @param amount The amount of XP to withdraw
     * @return true if successful, false otherwise
     */
    public boolean withdrawXP(Player player, int amount) {
        if (!playerXPData.hasStoredXP(player.getUniqueId(), amount)) {
            MessageUtils.sendError(player, "You don't have enough XP in your bank! You currently have " +
                                 playerXPData.getStoredXP(player.getUniqueId()) + " XP.");
            return false;
        }

        // Remove XP from storage
        playerXPData.removeStoredXP(player.getUniqueId(), amount);

        // Add XP to player
        player.giveExp(amount);

        MessageUtils.sendSuccess(player, "Successfully withdrew " + amount + " XP. You now have " +
                                playerXPData.getStoredXP(player.getUniqueId()) + " XP remaining in your bank.");
        return true;
    }

    /**
     * Gets the amount of XP stored for a player
     * @param player The player to check
     * @return The amount of XP stored
     */
    public int getStoredXP(Player player) {
        return playerXPData.getStoredXP(player.getUniqueId());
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