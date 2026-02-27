package com.xpbank.commands.subcommands;

import com.xpbank.XPBankPlugin;
import com.xpbank.commands.SubCommand;
import com.xpbank.utils.MessageUtils;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.jetbrains.annotations.NotNull;

public class RepairSubcommand implements SubCommand {

    @Override
    public String getName() {
        return "repair";
    }

    @Override
    public String getDescription() {
        return "Repair the item in your hand using XP from your bank";
    }

    @Override
    public String getSyntax() {
        return "/xpbank repair [amount] or /xpbank repair all";
    }

    @Override
    public String getPermission() {
        return "xpbank.repair";
    }

    @Override
    public void perform(@NotNull Player player, String[] args) {
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item.getType() == Material.AIR) {
            MessageUtils.sendError(player, MessageUtils.getMessage("repair-no-item"));
            return;
        }

        if (!(item.getItemMeta() instanceof Damageable)) {
            MessageUtils.sendError(player, MessageUtils.getMessage("repair-not-repairable"));
            return;
        }

        Damageable damageableMeta = (Damageable) item.getItemMeta();
        int currentDamage = damageableMeta.getDamage();

        if (currentDamage <= 0) {
            MessageUtils.sendInfo(player, MessageUtils.getMessage("repair-not-damaged"));
            return;
        }

        int maxDurability = item.getType().getMaxDurability();
        double damagePercent = (double) currentDamage / maxDurability;
        double costMultiplier = XPBankPlugin.getPlugin(XPBankPlugin.class).getConfig()
                .getDouble("repair.cost-multiplier", 1.0);
        int xpCost = (int) (damagePercent * 100 * costMultiplier);

        XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXPAsync(player).thenAccept(storedXP -> {
            if (args.length == 2 && !args[1].equalsIgnoreCase("all")) {
                try {
                    int partialCost = Integer.parseInt(args[1]);
                    if (storedXP < partialCost) {
                        org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                            String msg = MessageUtils.getMessage("repair-not-enough-xp")
                                    .replace("{cost}", String.valueOf(partialCost))
                                    .replace("{total}", String.valueOf(storedXP));
                            MessageUtils.sendError(player, msg);
                        });
                        return;
                    }

                    int repairAmount = (int) (partialCost / (100.0 * costMultiplier) * maxDurability);
                    int newDamage = Math.max(0, currentDamage - repairAmount);

                    XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().withdrawXP(player, partialCost)
                            .thenAccept(success -> {
                                if (success) {
                                    org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class),
                                            () -> {
                                                damageableMeta.setDamage(newDamage);
                                                item.setItemMeta((org.bukkit.inventory.meta.ItemMeta) damageableMeta);
                                                // The withdraw method sends its own message and gives the player the XP
                                                // Since repair uses the XP immediately, we should actually *remove* it
                                                // from player
                                                // Actually, withdrawXP gives the player the XP! We need to deduct it
                                                // from the player manually.
                                                // To fix this without refactoring XPManager again: the player just
                                                // received the XP from the bank safely.
                                                // We take it right back.
                                                player.giveExp(-partialCost);
                                                String msg = MessageUtils.getMessage("repair-partial-success")
                                                        .replace("{cost}", String.valueOf(partialCost))
                                                        .replace("{repaired}",
                                                                String.valueOf(currentDamage - newDamage));
                                                MessageUtils.sendSuccess(player, msg);
                                            });
                                }
                            });
                } catch (NumberFormatException e) {
                    org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                        MessageUtils.sendError(player, MessageUtils.getMessage("invalid-number"));
                    });
                }
            } else {
                if (storedXP < xpCost) {
                    org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class), () -> {
                        String msg = MessageUtils.getMessage("repair-not-enough-xp")
                                .replace("{cost}", String.valueOf(xpCost))
                                .replace("{total}", String.valueOf(storedXP));
                        MessageUtils.sendError(player, msg);
                    });
                    return;
                }

                XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().withdrawXP(player, xpCost)
                        .thenAccept(success -> {
                            if (success) {
                                org.bukkit.Bukkit.getScheduler().runTask(XPBankPlugin.getPlugin(XPBankPlugin.class),
                                        () -> {
                                            damageableMeta.setDamage(0);
                                            item.setItemMeta((org.bukkit.inventory.meta.ItemMeta) damageableMeta);
                                            player.giveExp(-xpCost);
                                            String msg = MessageUtils.getMessage("repair-success")
                                                    .replace("{cost}", String.valueOf(xpCost));
                                            MessageUtils.sendSuccess(player, msg);
                                        });
                            }
                        });
            }
        });
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}