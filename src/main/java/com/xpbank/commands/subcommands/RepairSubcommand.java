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
            MessageUtils.sendError(player, "You must hold an item to repair.");
            return;
        }
        
        if (!(item.getItemMeta() instanceof Damageable)) {
            MessageUtils.sendError(player, "That item cannot be repaired.");
            return;
        }
        
        Damageable damageableMeta = (Damageable) item.getItemMeta();
        int currentDamage = damageableMeta.getDamage();
        
        if (currentDamage <= 0) {
            MessageUtils.sendInfo(player, "That item is not damaged.");
            return;
        }
        
        // Calculate max durability for the item
        int maxDurability = item.getType().getMaxDurability();
        double damagePercent = (double) currentDamage / maxDurability;
        
        // Calculate XP cost (more damaged = more XP needed)
        // Base cost is damagePercent * 100 XP per percentage of damage
        int xpCost = (int) (damagePercent * 100);
        
        // If player specified an amount to repair partially
        if (args.length == 2) {
            if (args[1].equalsIgnoreCase("all")) {
                // Repair for full cost
                if (XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXP(player) < xpCost) {
                    MessageUtils.sendError(player, "You don't have enough XP in your bank! You need " + xpCost + " XP but only have " + 
                                         XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXP(player) + " XP.");
                    return;
                }
                
                boolean success = XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().withdrawXP(player, xpCost);
                if (success) {
                    damageableMeta.setDamage(0);
                    item.setItemMeta(damageableMeta);
                    MessageUtils.sendSuccess(player, "Successfully repaired your item for " + xpCost + " XP!");
                }
            } else {
                // Partial repair - try to parse the specific amount
                try {
                    int partialCost = Integer.parseInt(args[1]);
                    if (XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXP(player) < partialCost) {
                        MessageUtils.sendError(player, "You don't have enough XP in your bank! You need " + partialCost + " XP but only have " + 
                                             XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXP(player) + " XP.");
                        return;
                    }
                    
                    // Calculate how much damage we can repair with the given XP
                    int repairAmount = (int) (partialCost / 100.0 * maxDurability);
                    int newDamage = Math.max(0, currentDamage - repairAmount);
                    
                    boolean success = XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().withdrawXP(player, partialCost);
                    if (success) {
                        damageableMeta.setDamage(newDamage);
                        item.setItemMeta(damageableMeta);
                        MessageUtils.sendSuccess(player, "Successfully repaired your item for " + partialCost + " XP! Damage reduced by " + 
                                               (currentDamage - newDamage) + " points.");
                    }
                } catch (NumberFormatException e) {
                    MessageUtils.sendError(player, "Please specify a valid number, 'all', or leave blank for full repair cost.");
                }
            }
        } else {
            // Default behavior - repair for full cost
            if (XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXP(player) < xpCost) {
                MessageUtils.sendError(player, "You don't have enough XP in your bank! You need " + xpCost + " XP but only have " + 
                                     XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().getStoredXP(player) + " XP.");
                return;
            }
            
            boolean success = XPBankPlugin.getPlugin(XPBankPlugin.class).getXPManager().withdrawXP(player, xpCost);
            if (success) {
                damageableMeta.setDamage(0);
                item.setItemMeta(damageableMeta);
                MessageUtils.sendSuccess(player, "Successfully repaired your item for " + xpCost + " XP!");
            }
        }
    }

    @Override
    public boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission(getPermission());
    }
}