package com.xpbank.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface SubCommand {
    String getName();
    String getDescription();
    String getSyntax();
    String getPermission();
    void perform(@NotNull Player player, String[] args);
    boolean hasPermission(@NotNull CommandSender sender);
}