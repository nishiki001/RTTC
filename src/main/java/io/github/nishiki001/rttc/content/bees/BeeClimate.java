package io.github.nishiki001.rttc.content.bees;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelReader;

/** How warm a place is for bees, by its biome alone. Jungles are still mild: wild bees should like it where they live. */
public enum BeeClimate {
    COLD, MILD, HOT;

    private static final float MILD_FROM = 0.3F, HOT_FROM = 1;

    public static BeeClimate at(LevelReader level, BlockPos pos) {
        float temperature = level.getBiome(pos).value().getBaseTemperature();
        return temperature < MILD_FROM ? COLD : temperature < HOT_FROM ? MILD : HOT;
    }

    public Component title() {
        return Component.translatable("bees.rttc.climate." + ordinal());
    }
}
