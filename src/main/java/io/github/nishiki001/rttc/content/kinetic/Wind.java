package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.content.moon.DustStorm;
import io.github.nishiki001.rttc.content.moon.Planet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;

/**
 * What a windmill makes: the product of everything here. It is odd on purpose, so that there is something to work out; the wiki
 * (Wind-Power.md) prints it.
 */
public final class Wind {
    static final int BASE = 600;
    public static final int BEST_HEIGHT = 137;
    /** How many blocks away a windmill still takes wind from another. */
    static final int REACH = 32;

    private Wind() {}

    /** Not in the Nether, nor where there is no air. On Mars only in a dust storm. */
    public static boolean blows(Level level) {
        return level.dimensionType().hasSkyLight() && (Planet.of(level) == null || DustStorm.now(level) > 0);
    }

    /** Without anything that depends on the place: from 0.7 to 1 in clear weather, up to 2 in a storm. */
    public static double now(Level level) {
        return blows(level) ? weather(level) * gusts(level.getGameTime()) : 0;
    }

    /** The most that a windmill at this height makes in clear weather, in Nm. */
    public static int usual(int y) {
        return power(height(y), 1, 1, 1, 1);
    }

    /** A curve around the best height, down to nothing 90 blocks away. Every 7th level, like the best one, is better than the rest. */
    static double height(int y) {
        double off = (y - BEST_HEIGHT) / 90.0;
        return Math.max(0, 1 - off * off) * (Math.floorMod(y - BEST_HEIGHT, 7) == 0 ? 1 : 0.9);
    }

    static double space(int free, int all) {
        double open = free / (double) all;
        return open * open;
    }

    /** What one other windmill adds to {@link #neighbours}. */
    static double stolen(double distance) {
        return Math.max(0, 1 - distance / REACH);
    }

    static double neighbours(double stolen) {
        return 1 / (1 + stolen);
    }

    static double weather(Level level) {
        return Planet.of(level) == null ? weather(level.isRaining(), level.isThundering()) : DustStorm.wind(DustStorm.now(level));
    }

    /** One windmill at its best breaks wooden shafts in a thunderstorm, but not in rain. */
    static double weather(boolean raining, boolean thundering) {
        return thundering ? 2 : raining ? 1.3 : 1;
    }

    /** On windswept hills it blows as hard all the time. */
    static double gusts(Level level, BlockPos hub) {
        return level.getBiome(hub).is(Tags.Biomes.IS_WINDSWEPT) ? 1 : gusts(level.getGameTime());
    }

    /** A slow wave, not in step with the days. */
    static double gusts(long time) {
        return 0.85 + 0.15 * Math.sin(Mth.TWO_PI * (time % 7000) / 7000);
    }

    /** In Nm, rounded to tens. */
    static int power(double height, double space, double neighbours, double weather, double gusts) {
        return (int) Math.round(BASE * height * space * neighbours * weather * gusts / 10) * 10;
    }
}
