package com.xpbank.commands.subcommands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.SubCommand;
import com.xpbank.utils.MessageUtils;
import com.xpbank.utils.XPUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class StatusSubcommand implements SubCommand {

    @Override
    public String getName() {
        return "status";
    }

    @Override
    public String getDescription() {
        return "Check your current XP amount";
    }

    @Override
    public String getSyntax() {
        return "/xpbank status";
    }

    @Override
    public String getPermission() {
        return "xpbank.status";
    }

    @Override
    public void perform(@NotNull Player player, String[] args) {
        // Calculate the player's total XP
        int currentXP = XPUtils.getCurrentExp(player);
        int storedXP = XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXP(player);

        MessageUtils.sendInfo(player, "Current XP: " + currentXP);
        MessageUtils.sendInfo(player, "Stored in bank: " + storedXP);
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}