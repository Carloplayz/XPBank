package com.xpbank.utils;

import org.bukkit.entity.Player;

public class XPUtils {

    /**
     * Gets the total experience of a player (including both level and progress
     * to next level)
     *
     * @param player The player to get experience for
     * @return Total experience points
     */
    public static int getCurrentExp(Player player) {
        return (int) (getExpAtLevel(player.getLevel()) + Math.round(player.getExp() * player.getExpToLevel()));
    }

    /**
     * Calculates the total experience required to reach a certain level This is
     * the same as getExpAtLevel, kept for backward compatibility
     *
     * @param level The level to calculate experience for
     * @return Total experience required
     */
    public static long getExperienceAtLevel(int level) {
        return getExpAtLevel(level);
    }

    /**
     * Calculates the total experience required to reach a certain level
     *
     * @param level The level to calculate experience for
     * @return Total experience required
     */
    public static long getExpAtLevel(int level) {
        if (level <= 0) {
            return 0;
        } else if (level <= 16) {
            return (long) (Math.pow(level, 2) + 6L * level);
        } else if (level <= 31) {
            return (long) (2.5 * Math.pow(level, 2) - 40.5 * level + 360L);
        } else {
            return (long) (4.5 * Math.pow(level, 2) - 162.5 * level + 2220L);
        }
    }

    /**
     * Converts an amount of experience points to the equivalent number of
     * levels
     *
     * @param exp The experience points to convert
     * @return The number of levels
     */

    public static int getLevelForExp(long exp) {
        if (exp >= 1395) { // T32 = 1395
            // Solved for L from T = 4.5L^2 - 162.5L + 2220
            return (int) Math.floor((162.5 + Math.sqrt(26406.25 + 18.0 * (exp - 2220))) / 9.0);
        } else if (exp >= 352) { // T17 = 352
            // Solved for L from T = 2.5L^2 - 40.5L + 360
            return (int) Math.floor((40.5 + Math.sqrt(1640.25 + 10.0 * (exp - 360))) / 5.0);
        } else { // 0 <= exp < 352
            // Solved for L from T = L^2 + 6L
            return (int) Math.floor((-6.0 + Math.sqrt(36.0 + 4.0 * exp)) / 2.0);
        }
    }

    /**
     * Calculates the experience needed to go from one level to another
     *
     * @param fromLevel Starting level
     * @param toLevel   Ending level
     * @return Experience needed
     */
    public static long getExpNeededForLevelRange(int fromLevel, int toLevel) {
        if (fromLevel >= toLevel) {
            return 0;
        }

        return getExpAtLevel(toLevel) - getExpAtLevel(fromLevel);
    }

    /**
     * Gets the amount of experience progress to the next level
     *
     * @param player The player to get progress for
     * @return Amount of experience progress to next level
     */
    public static int getExpToNextLevel(Player player) {
        return player.getExpToLevel();
    }

    /**
     * Accurately sets the player's total experience natively.
     * Bukkit's giveExp with negative values often fails to decrease levels,
     * so this mathematically subtracts levels.
     * 
     * @param player The player
     * @param exp    The target XP points
     */
    public static void setTotalExperience(Player player, int exp) {
        if (exp < 0) {
            exp = 0;
        }

        int level = getLevelForExp(exp);
        int expForLevel = (int) getExpAtLevel(level);
        int remainder = exp - expForLevel;

        player.setLevel(level);
        player.setExp(0f);
        player.setTotalExperience(exp);

        if (player.getExpToLevel() > 0) {
            player.setExp((float) remainder / player.getExpToLevel());
        }
    }
}
