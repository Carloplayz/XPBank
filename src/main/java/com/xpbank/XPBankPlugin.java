package com.xpbank;

import com.xpbank.commands.XPBankCommand;
import com.xpbank.managers.XPManager;
import org.bukkit.plugin.java.JavaPlugin;

public class XPBankPlugin extends JavaPlugin {

    private XPManager xpManager;

    @Override
    public void onEnable() {
        // Plugin startup logic
        getLogger().info("XPBank has been enabled!");

        // Initialize managers
        this.xpManager = new XPManager(this);

        // Save default config if it doesn't exist
        saveDefaultConfig();

        // Register commands
        getCommand("xpbank").setExecutor(new XPBankCommand(this));

        // Register listeners
        getServer().getPluginManager().registerEvents(new com.xpbank.listeners.XPDeathListener(this), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        if (xpManager != null) {
            xpManager.close();
        }
        getLogger().info("XPBank has been disabled!");
    }

    public XPManager getXPManager() {
        return xpManager;
    }
}