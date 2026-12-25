package io.github.nishiki001.rttc.content.cavegas;

import io.github.nishiki001.rttc.content.geothermal.SteamHoodBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Gas leaks out of it into a deep cave. It does nothing by itself: what brings a flame near looks for seams (see {@link CaveGas}). After a flash the gas
 * needs a while to gather again, and where a flame stays it just burns off. A solid block on top keeps it in; a {@link SteamHoodBlock} catches it.
 */
public class GasSeamBlock extends Block {
    /** Whether enough has gathered for a flash. */
    public static final BooleanProperty GATHERED = BooleanProperty.create("gathered");
    /** In ticks, until there is enough again. */
    static final int GATHERS = 2 * 60 * 20;

    public GasSeamBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(GATHERED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GATHERED);
    }

    /** Not under a hood, a block or water. */
    static boolean leaks(BlockGetter level, BlockPos pos) {
        BlockPos top = pos.above();
        return level.getBlockState(top).getFluidState().isEmpty() && !level.getBlockState(top).isFaceSturdy(level, top, Direction.DOWN);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(GATHERED)) {
            return;
        }
        if (CaveGas.flameNear(level, pos)) {
            level.scheduleTick(pos, this, GATHERS);
        } else {
            level.setBlockAndUpdate(pos, state.setValue(GATHERED, true));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!leaks(level, pos)) {
            return;
        }
        double x = pos.getX() + 0.2 + 0.6 * random.nextDouble(), z = pos.getZ() + 0.2 + 0.6 * random.nextDouble();
        if (state.getValue(GATHERED)) {
            level.addParticle(ParticleTypes.WHITE_SMOKE, x, pos.getY() + 1.05, z, 0, 0.03, 0);
        } else if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, x, pos.getY() + 1.05, z, 0, 0.01, 0);
        }
        if (random.nextInt(12) == 0) {
            level.playLocalSound(pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.12F, 0.5F + 0.2F * random.nextFloat(), false);
        }
    }
}
