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
import java.util.LinkedHashMap;
import java.util.Map;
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

    public synchronized int getStoredXP(UUID playerUUID) {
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

    public synchronized void setStoredXP(UUID playerUUID, int amount) {
        String query = "INSERT OR REPLACE INTO player_xp (uuid, stored_xp) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, playerUUID.toString());
            statement.setInt(2, amount);
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to set stored XP for player " + playerUUID + ": " + e.getMessage());
        }
    }

    public synchronized void addStoredXP(UUID playerUUID, int amount) {
        String query = "UPDATE player_xp SET stored_xp = stored_xp + ? WHERE uuid = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, amount);
            statement.setString(2, playerUUID.toString());
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                // If no rows were updated, it means the player isn't in DB yet. Create them.
                setStoredXP(playerUUID, amount);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to add stored XP for player " + playerUUID + ": " + e.getMessage());
        }
    }

    public synchronized boolean removeStoredXP(UUID playerUUID, int amount) {
        String query = "UPDATE player_xp SET stored_xp = stored_xp - ? WHERE uuid = ? AND stored_xp >= ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, amount);
            statement.setString(2, playerUUID.toString());
            statement.setInt(3, amount);
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0; // True if the deduction naturally occurred
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to remove stored XP for player " + playerUUID + ": " + e.getMessage());
            return false;
        }
    }

    private void createPlayerEntry(UUID playerUUID) {
        // This will be handled by INSERT OR REPLACE in the setStoredXP method
        setStoredXP(playerUUID, 0);
    }

    public synchronized Map<UUID, Integer> getTopPlayers(int limit) {
        Map<UUID, Integer> topPlayers = new LinkedHashMap<>();
        String query = "SELECT uuid, stored_xp FROM player_xp ORDER BY stored_xp DESC LIMIT ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    topPlayers.put(UUID.fromString(resultSet.getString("uuid")), resultSet.getInt("stored_xp"));
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get top players: " + e.getMessage());
        }

        return topPlayers;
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