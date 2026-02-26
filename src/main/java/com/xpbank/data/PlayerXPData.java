package com.xpbank.data;

import com.xpbank.database.DatabaseManager;
import java.util.UUID;

public class PlayerXPData {

    private final DatabaseManager databaseManager;

    public PlayerXPData(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    /**
     * Sets the stored XP for a player
     * @param playerId The UUID of the player
     * @param xp The amount of XP to store
     */
    public void setStoredXP(UUID playerId, int xp) {
        databaseManager.setStoredXP(playerId, Math.max(0, xp)); // Ensure XP is not negative
    }

    /**
     * Gets the stored XP for a player
     * @param playerId The UUID of the player
     * @return The amount of XP stored, or 0 if none is stored
     */
    public int getStoredXP(UUID playerId) {
        return databaseManager.getStoredXP(playerId);
    }

    /**
     * Adds XP to a player's stored amount
     * @param playerId The UUID of the player
     * @param xp The amount of XP to add
     */
    public void addStoredXP(UUID playerId, int xp) {
        databaseManager.addStoredXP(playerId, xp);
    }

    /**
     * Removes XP from a player's stored amount
     * @param playerId The UUID of the player
     * @param xp The amount of XP to remove
     * @return true if there was enough XP to remove, false otherwise
     */
    public boolean removeStoredXP(UUID playerId, int xp) {
        return databaseManager.removeStoredXP(playerId, xp);
    }

    /**
     * Checks if a player has a specific amount of stored XP
     * @param playerId The UUID of the player
     * @param xp The amount of XP to check for
     * @return true if the player has at least the specified amount of XP
     */
    public boolean hasStoredXP(UUID playerId, int xp) {
        return getStoredXP(playerId) >= xp;
    }
}