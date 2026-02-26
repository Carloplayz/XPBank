package com.xpbank.utils;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MessageUtils {

    // Color codes
    public static final String PREFIX = "§6[§eXPBank§6] §r";
    public static final String SUCCESS = "§a";
    public static final String ERROR = "§c";
    public static final String INFO = "§e";
    public static final String WARNING = "§6";

    public static void sendSuccess(Player player, String message) {
        player.sendMessage(PREFIX + SUCCESS + message);
    }

    public static void sendError(Player player, String message) {
        player.sendMessage(PREFIX + ERROR + message);
    }

    public static void sendInfo(Player player, String message) {
        player.sendMessage(PREFIX + INFO + message);
    }

    public static void sendWarning(Player player, String message) {
        player.sendMessage(PREFIX + WARNING + message);
    }

    public static void sendSuccess(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + SUCCESS + message);
    }

    public static void sendError(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + ERROR + message);
    }

    public static void sendInfo(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + INFO + message);
    }

    public static void sendWarning(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + WARNING + message);
    }
}