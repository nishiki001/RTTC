package io.github.nishiki001.rttc.content.seafloor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** The top of a black smoker. Nobody can break it, like a steam vent. A {@link MineralTrapBlock} catches what comes out. */
public class SmokerVentBlock extends Block {
    private static final int PUFF = 30;

    public SmokerVentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        BlockPos top = pos.above();
        if (level.getBlockState(top).isFaceSturdy(level, top, Direction.DOWN)) {
            return;
        }
        for (int i = 0; i < PUFF; i++) {
            level.addAlwaysVisibleParticle(ParticleTypes.SQUID_INK, true, pos.getX() + 0.3 + 0.4 * random.nextDouble(), pos.getY() + 1.1, pos.getZ() + 0.3 + 0.4 * random.nextDouble(),
                    0.03 * random.nextGaussian(), 0.05 + 0.5 * random.nextDouble(), 0.03 * random.nextGaussian());
        }
        if (random.nextInt(4) == 0) {
            level.playLocalSound(pos, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.BLOCKS, 0.6F, 0.5F, false);
        }
    }
}
