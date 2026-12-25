package io.github.nishiki001.rttc.content.geothermal;

import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Where steam comes out of the ground, at the bottom of a hot spring. Nobody can break it, so nobody loses one by accident. A {@link SteamHoodBlock} catches the steam. */
public class SteamVentBlock extends Block {
    /** One puff in so many is a high one. */
    private static final int HIGH_ONE_IN = 8, DEEPEST = 2;

    public SteamVentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        BlockPos top = pos.above();
        for (int i = 0; i < DEEPEST && !level.getFluidState(top).isEmpty() && !level.getBlockState(top).is(ModBlocks.STEAM_HOOD); i++) {
            top = top.above();
        }
        if (level.getBlockState(top).is(ModBlocks.STEAM_HOOD) || level.getBlockState(top).isFaceSturdy(level, top, Direction.DOWN)) {
            return;
        }
        boolean high = random.nextInt(HIGH_ONE_IN) == 0;
        for (int i = high ? 40 : 6; i > 0; i--) {
            level.addAlwaysVisibleParticle(ParticleTypes.CLOUD, true, top.getX() + 0.3 + 0.4 * random.nextDouble(), top.getY() + 0.1, top.getZ() + 0.3 + 0.4 * random.nextDouble(),
                    0.04 * random.nextGaussian(), random.nextDouble() * (high ? 1.1 : 0.2), 0.04 * random.nextGaussian());
        }
        level.playLocalSound(pos, high ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, high ? 0.5F : 0.3F, high ? 0.5F : 1, false);
    }
}
