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

        XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXPAsync(player).thenAccept(storedXP -> {
            org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                String currentMsg = MessageUtils.getMessage("status.current").replace("{xp}",
                        String.valueOf(currentXP));
                String bankMsg = MessageUtils.getMessage("status.bank").replace("{total}", String.valueOf(storedXP));

                MessageUtils.sendInfo(player, currentMsg);
                MessageUtils.sendInfo(player, bankMsg);
            });
        });
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}