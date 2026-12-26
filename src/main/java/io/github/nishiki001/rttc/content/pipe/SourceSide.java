package io.github.nishiki001.rttc.content.pipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** The one side at which an extractor pipe takes things out, as a thick end. A wrench turns it to the next block that it could be. */
final class SourceSide {
    static final DirectionProperty SIDE = DirectionProperty.create("source");

    private SourceSide() {}

    /** Whether there is something to take from: neither a pipe nor what drives it. */
    private static boolean fits(Level level, BlockPos pos, BlockState state, Direction side) {
        BlockPos next = pos.relative(side);
        if (!PipeShapeBlock.isConnected(state, side)) {
            return false;
        }
        if (!level.isLoaded(next)) {
            return side == state.getValue(SIDE); // it was, when it was last seen
        }
        BlockState there = level.getBlockState(next);
        return !((PipeShapeBlock) state.getBlock()).isPipe(there.getBlock()) && !ActuatorBlock.drives(there, side.getOpposite());
    }

    /** The same one as long as there is something, or else another. */
    static BlockState keep(Level level, BlockPos pos, BlockState state) {
        return fits(level, pos, state, state.getValue(SIDE)) ? state : next(level, pos, state);
    }

    static BlockState next(Level level, BlockPos pos, BlockState state) {
        Direction[] sides = Direction.values();
        for (int i = 1; i < sides.length; i++) {
            Direction side = sides[(state.getValue(SIDE).ordinal() + i) % sides.length];
            if (fits(level, pos, state, side)) {
                return state.setValue(SIDE, side);
            }
        }
        return state;
    }
}
