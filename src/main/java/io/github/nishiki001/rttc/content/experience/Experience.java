package io.github.nishiki001.rttc.content.experience;

import net.minecraft.world.entity.player.Player;

/** Points and levels, counted from the levels: vanilla's own total also keeps what was spent on enchanting. */
final class Experience {
    /** In mB, for a point: a bucket is 50. Most mods agree on that. */
    static final int POINT = 20;

    private Experience() {}

    /** What it takes to get from nothing to this level, in points. */
    private static int until(int level) {
        return level <= 16 ? level * (level + 6)
                : (int) Math.min(Integer.MAX_VALUE / 2, level <= 31 ? 2.5 * level * level - 40.5 * level + 360 : 4.5 * level * level - 162.5 * level + 2220);
    }

    private static int inThisLevel(Player player) {
        return Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
    }

    static int points(Player player) {
        return until(player.experienceLevel) + inThisLevel(player);
    }

    /** Down to the start of this level, or of the last one. */
    static int toLevelBelow(Player player) {
        int here = inThisLevel(player);
        return here > 0 || player.experienceLevel == 0 ? here : until(player.experienceLevel) - until(player.experienceLevel - 1);
    }

    static int toLevelAbove(Player player) {
        return player.getXpNeededForNextLevel() - inThisLevel(player);
    }

    /** Gives them so many points, or takes them away, and returns how many that really were. */
    static int change(Player player, int points) {
        int before = points(player);
        player.giveExperiencePoints(points);
        return points(player) - before;
    }
}
