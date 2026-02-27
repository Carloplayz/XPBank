package com.xpbank.data;

import com.xpbank.database.DatabaseManager;
import java.util.Map;
import java.util.UUID;

public class PlayerXPData {

    private final DatabaseManager databaseManager;

    public PlayerXPData(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    /**
     * Sets the stored XP for a player
     * 
     * @param playerId The UUID of the player
     * @param xp       The amount of XP to store
     */
    public void setStoredXP(UUID playerId, int xp) {
        databaseManager.setStoredXP(playerId, Math.max(0, xp)); // Ensure XP is not negative
    }

    public java.util.concurrent.CompletableFuture<Void> setStoredXPAsync(UUID playerId, int xp) {
        return databaseManager.setStoredXPAsync(playerId, Math.max(0, xp));
    }

    /**
     * Gets the stored XP for a player
     * 
     * @param playerId The UUID of the player
     * @return The amount of XP stored, or 0 if none is stored
     */
    public int getStoredXP(UUID playerId) {
        return databaseManager.getStoredXP(playerId);
    }

    public java.util.concurrent.CompletableFuture<Integer> getStoredXPAsync(UUID playerId) {
        return databaseManager.getStoredXPAsync(playerId);
    }

    /**
     * Adds XP to a player's stored amount
     * 
     * @param playerId The UUID of the player
     * @param xp       The amount of XP to add
     */
    public void addStoredXP(UUID playerId, int xp) {
        databaseManager.addStoredXP(playerId, xp);
    }

    public java.util.concurrent.CompletableFuture<Void> addStoredXPAsync(UUID playerId, int xp) {
        return databaseManager.addStoredXPAsync(playerId, xp);
    }

    /**
     * Removes XP from a player's stored amount
     * 
     * @param playerId The UUID of the player
     * @param xp       The amount of XP to remove
     * @return true if there was enough XP to remove, false otherwise
     */
    public boolean removeStoredXP(UUID playerId, int xp) {
        return databaseManager.removeStoredXP(playerId, xp);
    }

    public java.util.concurrent.CompletableFuture<Boolean> removeStoredXPAsync(UUID playerId, int xp) {
        return databaseManager.removeStoredXPAsync(playerId, xp);
    }

    /**
     * Checks if a player has a specific amount of stored XP
     * 
     * @param playerId The UUID of the player
     * @param xp       The amount of XP to check for
     * @return true if the player has at least the specified amount of XP
     */
    public boolean hasStoredXP(UUID playerId, int xp) {
        return getStoredXP(playerId) >= xp;
    }

    public java.util.concurrent.CompletableFuture<Boolean> hasStoredXPAsync(UUID playerId, int xp) {
        return databaseManager.getStoredXPAsync(playerId).thenApply(stored -> stored >= xp);
    }

    public java.util.concurrent.CompletableFuture<Map<UUID, Integer>> getTopPlayersAsync(int limit) {
        java.util.concurrent.CompletableFuture<Map<UUID, Integer>> future = new java.util.concurrent.CompletableFuture<>();
        org.bukkit.Bukkit.getScheduler()
                .runTaskAsynchronously(com.xpbank.XPBankPlugin.getPlugin(com.xpbank.XPBankPlugin.class), () -> {
                    future.complete(databaseManager.getTopPlayers(limit));
                });
        return future;
    }
}