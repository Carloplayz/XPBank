package com.xpbank.commands.subcommands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.SubCommand;
import com.xpbank.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

public class TopSubcommand implements SubCommand {

    @Override
    public String getName() {
        return "top";
    }

    @Override
    public String getDescription() {
        return "View the players with the most stored XP";
    }

    @Override
    public String getSyntax() {
        return "/xpbank top";
    }

    @Override
    public String getPermission() {
        return "xpbank.top";
    }

    @Override
    public void perform(@NotNull Player player, String[] args) {
        int limit = XPBankPlugin.getPlugin(XPBankPlugin.class).getConfig().getInt("settings.top-limit", 10);

        MessageUtils.sendInfo(player, "Fetching top " + limit + " richest XP bankers...");

        XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getPlayerXPData().getTopPlayersAsync(limit)
                .thenAccept(topPlayers -> {
                    Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                        if (topPlayers.isEmpty()) {
                            MessageUtils.sendInfo(player, "The bank is completely empty!");
                            return;
                        }

                        player.sendMessage(MessageUtils.getMessage("top-header"));
                        int rank = 1;
                        for (Map.Entry<UUID, Integer> entry : topPlayers.entrySet()) {
                            OfflinePlayer target = Bukkit.getOfflinePlayer(entry.getKey());
                            String name = target.getName() != null ? target.getName() : "Unknown";

                            String lineMsg = MessageUtils.getMessage("top-line")
                                    .replace("{rank}", String.valueOf(rank))
                                    .replace("{player}", name)
                                    .replace("{amount}", String.valueOf(entry.getValue()));
                            player.sendMessage(lineMsg);
                            rank++;
                        }
                        player.sendMessage(MessageUtils.getMessage("top-footer"));
                    });
                });
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}
