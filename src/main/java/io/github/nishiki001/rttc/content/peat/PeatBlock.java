package io.github.nishiki001.rttc.content.peat;

import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/** Wet from the bog. In the sun it dries to fuel. In a flooded field, one block under water, it turns the dirt beside it into more peat. */
public class PeatBlock extends Block {
    /** One in so many random ticks. */
    private static final int SPREADS = 2;

    public PeatBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (dries(level, pos)) {
            level.setBlockAndUpdate(pos, ModBlocks.DRIED_PEAT.get().defaultBlockState());
        } else if (random.nextInt(SPREADS) == 0) {
            spread(level, pos.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random)));
        }
    }

    private static boolean dries(ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (level.isLoaded(pos.relative(side)) && level.getFluidState(pos.relative(side)).is(FluidTags.WATER)) {
                return false;
            }
        }
        BlockPos top = pos.above();
        return level.dimensionType().ultraWarm() || level.isDay() && level.canSeeSky(top) && !level.isRainingAt(top);
    }

    private static void spread(ServerLevel level, BlockPos to) {
        if (level.isLoaded(to) && level.getBlockState(to).is(Blocks.DIRT) && level.getFluidState(to.above()).is(Fluids.WATER) && level.getBlockState(to.above(2)).isAir()) {
            level.setBlockAndUpdate(to, ModBlocks.PEAT.get().defaultBlockState());
        }
    }
}
