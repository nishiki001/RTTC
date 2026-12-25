package io.github.nishiki001.rttc.content.storm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Where it snows, two nights out of three. The sky shows them, and a {@link LightningTowerBlock} draws power out of them. */
public final class NorthernLights {
    private static final int DAY = 24_000, NOON = 6000, DUSK = 13_000, DAWN = 23_000, NIGHTS = 3;

    private NorthernLights() {}

    /** Whether this is a place and a night for them. The same from noon to noon, so that it doesn't change during a night. */
    public static boolean areDue(Level level, BlockPos pos) {
        return level.dimensionType().natural() && isTheirNight(level.getDayTime()) && level.getBiome(pos).value().coldEnoughToSnow(pos);
    }

    static boolean shine(Level level, BlockPos pos) {
        return isDark(level.getDayTime()) && !level.isRaining() && areDue(level, pos);
    }

    static boolean isTheirNight(long dayTime) {
        return Math.floorMod(Math.floorDiv(dayTime - NOON, DAY), NIGHTS) != NIGHTS - 1;
    }

    static boolean isDark(long dayTime) {
        long time = Math.floorMod(dayTime, DAY);
        return time >= DUSK && time < DAWN;
    }
}
