package com.xpbank.listeners;

import com.xpbank.XPBankPlugin;
import com.xpbank.utils.MessageUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class XPDeathListener implements Listener {

    private final XPBankPlugin plugin;

    public XPDeathListener(XPBankPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        boolean deathPenaltyEnabled = plugin.getConfig().getBoolean("death.penalty-enabled", false);
        if (!deathPenaltyEnabled)
            return;

        double penaltyPercentage = plugin.getConfig().getDouble("death.penalty-percentage", 0.10);
        boolean dropLostXp = plugin.getConfig().getBoolean("death.drop-lost-xp", true);

        plugin.getXPManager().getStoredXPAsync(player).thenAccept(stored -> {
            if (stored <= 0)
                return;

            int lostAmount = (int) (stored * penaltyPercentage);
            if (lostAmount <= 0)
                return;

            plugin.getXPManager().getPlayerXPData().removeStoredXPAsync(player.getUniqueId(), lostAmount)
                    .thenAccept(success -> {
                        if (success) {
                            org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                                String msg = MessageUtils.getMessage("death-penalty")
                                        .replace("{lost}", String.valueOf(lostAmount));
                                MessageUtils.sendWarning(player, msg);

                                if (dropLostXp) {
                                    // Drop the lost XP naturally at the death location
                                    player.getWorld().spawn(player.getLocation(), org.bukkit.entity.ExperienceOrb.class,
                                            orb -> {
                                                orb.setExperience(lostAmount);
                                            });
                                }
                            });
                        }
                    });
        });
    }
}
