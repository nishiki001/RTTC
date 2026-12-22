package io.github.nishiki001.rttc.content.kinetic;

import net.minecraft.util.Mth;

/**
 * What a windmill makes: the product of everything here. It is odd on purpose, so that there is something to work out; the wiki
 * (Wind-Power.md) prints it.
 */
final class Wind {
    static final int BASE = 600;
    static final int BEST_HEIGHT = 137;
    /** How many blocks away a windmill still takes wind from another. */
    static final int REACH = 32;

    private Wind() {}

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

    /** One windmill at its best breaks wooden shafts in a thunderstorm, but not in rain. */
    static double weather(boolean raining, boolean thundering) {
        return thundering ? 2 : raining ? 1.3 : 1;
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
