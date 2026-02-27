package com.xpbank.database;

import com.xpbank.XPBankPlugin;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

public class DatabaseManager {

    private final XPBankPlugin plugin;
    private Connection connection;

    public DatabaseManager(XPBankPlugin plugin) {
        this.plugin = plugin;
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            String dbPath = new File(plugin.getDataFolder(), "xpbank.db").getAbsolutePath();
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);

            createPlayerDataTable();
        } catch (ClassNotFoundException | SQLException e) {
            plugin.getLogger().severe("Failed to initialize database: " + e.getMessage());
        }
    }

    private void createPlayerDataTable() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(
                    "CREATE TABLE IF NOT EXISTS player_xp (" +
                            "uuid TEXT PRIMARY KEY," +
                            "stored_xp INTEGER NOT NULL DEFAULT 0" +
                            ")");
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to close database connection: " + e.getMessage());
        }
    }

    public int getStoredXP(UUID playerUUID) {
        String query = "SELECT stored_xp FROM player_xp WHERE uuid = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, playerUUID.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("stored_xp");
                } else {
                    // Player doesn't exist in the database, create a new entry
                    createPlayerEntry(playerUUID);
                    return 0;
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get stored XP for player " + playerUUID + ": " + e.getMessage());
            return 0;
        }
    }

    public void setStoredXP(UUID playerUUID, int amount) {
        String query = "INSERT OR REPLACE INTO player_xp (uuid, stored_xp) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, playerUUID.toString());
            statement.setInt(2, amount);
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to set stored XP for player " + playerUUID + ": " + e.getMessage());
        }
    }

    public void addStoredXP(UUID playerUUID, int amount) {
        int currentXP = getStoredXP(playerUUID);
        setStoredXP(playerUUID, currentXP + amount);
    }

    public boolean removeStoredXP(UUID playerUUID, int amount) {
        int currentXP = getStoredXP(playerUUID);

        if (currentXP >= amount) {
            setStoredXP(playerUUID, currentXP - amount);
            return true;
        }

        return false;
    }

    private void createPlayerEntry(UUID playerUUID) {
        // This will be handled by INSERT OR REPLACE in the setStoredXP method
        setStoredXP(playerUUID, 0);
    }

    public java.util.concurrent.CompletableFuture<Integer> getStoredXPAsync(UUID playerUUID) {
        java.util.concurrent.CompletableFuture<Integer> future = new java.util.concurrent.CompletableFuture<>();
        org.bukkit.Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            future.complete(getStoredXP(playerUUID));
        });
        return future;
    }

    public java.util.concurrent.CompletableFuture<Void> setStoredXPAsync(UUID playerUUID, int amount) {
        java.util.concurrent.CompletableFuture<Void> future = new java.util.concurrent.CompletableFuture<>();
        org.bukkit.Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            setStoredXP(playerUUID, amount);
            future.complete(null);
        });
        return future;
    }

    public java.util.concurrent.CompletableFuture<Void> addStoredXPAsync(UUID playerUUID, int amount) {
        java.util.concurrent.CompletableFuture<Void> future = new java.util.concurrent.CompletableFuture<>();
        org.bukkit.Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            addStoredXP(playerUUID, amount);
            future.complete(null);
        });
        return future;
    }

    public java.util.concurrent.CompletableFuture<Boolean> removeStoredXPAsync(UUID playerUUID, int amount) {
        java.util.concurrent.CompletableFuture<Boolean> future = new java.util.concurrent.CompletableFuture<>();
        org.bukkit.Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            future.complete(removeStoredXP(playerUUID, amount));
        });
        return future;
    }

    public Connection getConnection() {
        return connection;
    }
}