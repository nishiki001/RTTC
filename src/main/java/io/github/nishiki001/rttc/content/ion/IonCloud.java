package io.github.nishiki001.rttc.content.ion;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.electric.EnergyItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The violet part of the asteroid belt. The air there is full of charge, or would be if there were any. */
public final class IonCloud {
    public static final ResourceKey<Biome> BIOME = ResourceKey.create(Registries.BIOME, RTTC.id("ion_cloud"));
    /** For everything that one player carries. */
    public static final int WATTS = 2_000;
    private static final int INTERVAL = 20;

    private IonCloud() {}

    public static boolean isAt(LevelReader level, BlockPos pos) {
        return level.getBiome(pos).is(BIOME);
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().dimension() == Planet.BELT.level && !player.level().isClientSide && player.tickCount % INTERVAL == 0 && player.isAlive()
                && isAt(player.level(), player.blockPosition())) {
            EnergyItem.chargeAll(player, WATTS * INTERVAL / 20);
        }
    }
}
