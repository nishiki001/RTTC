package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there so that the smoke is seen from far away. It holds nothing, and only the highest part ticks, on the client. */
public class SmokestackBlockEntity extends BlockEntity {
    private static final double RISE = 0.07, WIND = 0.012;

    public SmokestackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SMOKESTACK.get(), pos, state);
    }

    /** Big soft clouds, as from a signal fire. */
    static void clientTick(Level level, BlockPos pos, BlockState state, SmokestackBlockEntity stack) {
        double x = pos.getX() + 0.35 + level.random.nextDouble() * 0.3, y = pos.getY() + 1, z = pos.getZ() + 0.35 + level.random.nextDouble() * 0.3;
        if (level.random.nextInt(2) == 0) {
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x, y, z, WIND, RISE, 0);
        }
        if (level.random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.LARGE_SMOKE, x, y, z, 0, RISE, 0);
        }
    }
}
