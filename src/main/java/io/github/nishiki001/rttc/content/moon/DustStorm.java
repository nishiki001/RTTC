package io.github.nishiki001.rttc.content.moon;

import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.world.level.Level;

/**
 * The weather of Mars. It only depends on the clock of the world, so the server and every client know it without telling each other, and
 * nothing has to be saved. There is one storm in every half hour.
 */
public final class DustStorm {
    static final int CYCLE = 36_000, LENGTH = 4800;
    /** How long it takes to come and to go, and how long a weather station knows before. */
    static final int RAMP = 400;
    public static final int WARNING = 2400;
    /** What it takes off the sun, and what its wind is worth, compared to clear weather at home. Less than wooden shafts can bear. */
    private static final double DARK = 0.8, WIND = 1.3;

    private DustStorm() {}

    /** After the beginning of its half hour, never so early that nobody could be warned. */
    private static long start(long cycle) {
        return WARNING + Math.floorMod(HashCommon.mix(cycle + 1), CYCLE - LENGTH - WARNING);
    }

    /** From 0 to 1. */
    static double strength(long time) {
        long since = Math.floorMod(time, CYCLE) - start(Math.floorDiv(time, CYCLE));
        return Math.clamp(Math.min(since, LENGTH - since) / (double) RAMP, 0, 1);
    }

    /** Until the storm is over, or until the next one. */
    static long untilChange(long time) {
        long cycle = Math.floorDiv(time, CYCLE), since = Math.floorMod(time, CYCLE) - start(cycle);
        return since < 0 ? -since : since < LENGTH ? LENGTH - since : CYCLE - start(cycle) - since + start(cycle + 1);
    }

    /** From 0 to 1, and 0 anywhere else than on Mars. */
    public static double now(Level level) {
        return Planet.of(level) == Planet.MARS ? strength(level.getGameTime()) : 0;
    }

    /** Only for Mars. */
    public static long untilChange(Level level) {
        return untilChange(level.getGameTime());
    }

    /** What is left of the sun. */
    public static double sun(double strength) {
        return 1 - DARK * strength;
    }

    /** Like {@code Wind.weather}. */
    public static double wind(double strength) {
        return WIND * strength;
    }
}
