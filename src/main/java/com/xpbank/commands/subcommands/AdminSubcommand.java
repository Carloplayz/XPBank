package com.xpbank.commands.subcommands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.SubCommand;
import com.xpbank.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AdminSubcommand implements SubCommand {

    @Override
    public String getName() {
        return "admin";
    }

    @Override
    public String getDescription() {
        return "Admin tools for managing player XP banks";
    }

    @Override
    public String getSyntax() {
        return "/xpbank admin <add|remove|set|check> <player> [amount]";
    }

    @Override
    public String getPermission() {
        return XPBankPlugin.getPlugin(XPBankPlugin.class).getConfig().getString("settings.admin-permission",
                "xpbank.admin");
    }

    @Override
    public void perform(@NotNull Player player, String[] args) {
        if (args.length < 3) {
            MessageUtils.sendError(player, MessageUtils.getMessage("admin.usage"));
            return;
        }

        String action = args[1].toLowerCase();
        String targetName = args[2];
        OfflinePlayer target = Bukkit.getOfflinePlayerIfCached(targetName);

        if (target == null) {
            Player onlineTarget = Bukkit.getPlayerExact(targetName);
            if (onlineTarget != null) {
                target = onlineTarget;
            } else {
                target = Bukkit.getOfflinePlayer(targetName); // Get offline data if they ever logged in
                if (!target.hasPlayedBefore() && !target.isOnline()) {
                    MessageUtils.sendError(player, MessageUtils.getMessage("admin.player-not-found"));
                    return;
                }
            }
        }

        if (action.equals("check")) {
            XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getPlayerXPData()
                    .getStoredXPAsync(target.getUniqueId()).thenAccept(stored -> {
                        org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                            String msg = MessageUtils.getMessage("admin.check")
                                    .replace("{target}", targetName)
                                    .replace("{total}", String.valueOf(stored));
                            MessageUtils.sendInfo(player, msg);
                        });
                    });
            return;
        }

        if (args.length < 4) {
            MessageUtils.sendError(player, MessageUtils.getMessage("admin.usage"));
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[3]);
            if (amount < 0)
                throw new NumberFormatException();
        } catch (NumberFormatException e) {
            MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
            return;
        }

        switch (action) {
            case "add":
                XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getPlayerXPData()
                        .addStoredXPAsync(target.getUniqueId(), amount).thenAccept(v -> {
                            org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                                String msg = MessageUtils.getMessage("admin.add-success")
                                        .replace("{target}", targetName)
                                        .replace("{amount}", String.valueOf(amount));
                                MessageUtils.sendSuccess(player, msg);
                            });
                        });
                break;
            case "remove":
                XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getPlayerXPData()
                        .removeStoredXPAsync(target.getUniqueId(), amount).thenAccept(success -> {
                            org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                                if (success) {
                                    String msg = MessageUtils.getMessage("admin.remove-success")
                                            .replace("{target}", targetName)
                                            .replace("{amount}", String.valueOf(amount));
                                    MessageUtils.sendSuccess(player, msg);
                                } else {
                                    MessageUtils.sendError(player,
                                            "Player doesn't have enough XP to remove that much.");
                                }
                            });
                        });
                break;
            case "set":
                XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getPlayerXPData()
                        .setStoredXPAsync(target.getUniqueId(), amount).thenAccept(v -> {
                            org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                                String msg = MessageUtils.getMessage("admin.set-success")
                                        .replace("{target}", targetName)
                                        .replace("{amount}", String.valueOf(amount));
                                MessageUtils.sendSuccess(player, msg);
                            });
                        });
                break;
            default:
                MessageUtils.sendError(player, MessageUtils.getMessage("admin.usage"));
                break;
        }
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}
