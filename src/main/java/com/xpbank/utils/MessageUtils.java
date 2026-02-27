package com.xpbank.utils;

import com.xpbank.XPBankPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class MessageUtils {

    public static String getPrefix() {
        XPBankPlugin plugin = XPBankPlugin.getPlugin(XPBankPlugin.class);
        return format(plugin.getConfig().getString("messages.prefix", "&6[&eXPBank&6] &r"));
    }

    public static String getSuccessColor() {
        XPBankPlugin plugin = XPBankPlugin.getPlugin(XPBankPlugin.class);
        return format(plugin.getConfig().getString("messages.success", "&a"));
    }

    public static String getErrorColor() {
        XPBankPlugin plugin = XPBankPlugin.getPlugin(XPBankPlugin.class);
        return format(plugin.getConfig().getString("messages.error", "&c"));
    }

    public static String getInfoColor() {
        XPBankPlugin plugin = XPBankPlugin.getPlugin(XPBankPlugin.class);
        return format(plugin.getConfig().getString("messages.info", "&e"));
    }

    public static String getWarningColor() {
        XPBankPlugin plugin = XPBankPlugin.getPlugin(XPBankPlugin.class);
        return format(plugin.getConfig().getString("messages.warning", "&6"));
    }

    public static String getMessage(String path) {
        XPBankPlugin plugin = XPBankPlugin.getPlugin(XPBankPlugin.class);
        return format(plugin.getConfig().getString("messages." + path, path));
    }

    public static String format(String message) {
        if (message == null)
            return "";
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public static void sendSuccess(CommandSender sender, String message) {
        sender.sendMessage(getPrefix() + getSuccessColor() + message);
    }

    public static void sendError(CommandSender sender, String message) {
        sender.sendMessage(getPrefix() + getErrorColor() + message);
    }

    public static void sendInfo(CommandSender sender, String message) {
        sender.sendMessage(getPrefix() + getInfoColor() + message);
    }

    public static void sendWarning(CommandSender sender, String message) {
        sender.sendMessage(getPrefix() + getWarningColor() + message);
    }
}