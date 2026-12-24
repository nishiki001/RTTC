package io.github.nishiki001.rttc.machine;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * Boards on a wall: several side by side and above each other are one big one, which the one at the bottom left draws; the others do nothing.
 * It isn't a multiblock, because any rectangle will do and a single one works, too. It gets a tick whenever it may have to draw from now on.
 */
public abstract class WallBoardBlock extends HangingBlock implements EntityBlock {
    private static final int WIDEST = 8, HIGHEST = 5;

    /** How many boards belong together. */
    public record Size(int wide, int high) {}

    protected WallBoardBlock(Properties properties) {
        super(properties, 0, 2);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** To the right, for whoever looks at it. */
    public static Direction right(BlockState state) {
        return state.getValue(FACING).getCounterClockWise();
    }

    private static boolean joins(BlockGetter level, BlockPos pos, BlockPos other, BlockState state) {
        return level.getBlockState(other) == state && ((WallBoardBlock) state.getBlock()).belong(level, pos, other);
    }

    /** Whether two boards of this kind that hang the same way can be parts of one. */
    protected boolean belong(BlockGetter level, BlockPos pos, BlockPos other) {
        return true;
    }

    /** Null if another one draws. What sticks out of the rectangle stays dark. */
    @Nullable
    public static Size size(BlockGetter level, BlockPos pos, BlockState state) {
        Direction right = right(state);
        if (joins(level, pos, pos.relative(right, -1), state) || joins(level, pos, pos.below(), state)) {
            return null;
        }
        int wide = 1, high = 1;
        while (wide < WIDEST && joins(level, pos, pos.relative(right, wide), state)) {
            wide++;
        }
        while (high < HIGHEST && isRow(level, pos, high, state, wide)) {
            high++;
        }
        return new Size(wide, high);
    }

    private static boolean isRow(BlockGetter level, BlockPos pos, int up, BlockState state, int wide) {
        for (int i = 0; i < wide; i++) {
            if (!joins(level, pos, pos.above(up).relative(right(state), i), state)) {
                return false;
            }
        }
        return true;
    }

    /** The one that draws this one, too, or null. */
    @Nullable
    protected static BlockPos first(BlockGetter level, BlockPos pos, BlockState state) {
        for (int down = 0; down < HIGHEST; down++) {
            for (int left = 0; left < WIDEST; left++) {
                BlockPos first = pos.below(down).relative(right(state), -left);
                Size size = level.getBlockState(first) == state ? size(level, first, state) : null;
                if (size != null && left < size.wide && down < size.high) {
                    return first;
                }
            }
        }
        return null;
    }

    /** Only on walls. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return context.getClickedFace().getAxis().isVertical() ? null : super.getStateForPlacement(context);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    /** It may have to draw from now on. */
    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        level.scheduleTick(pos, this, 1);
        return super.updateShape(state, side, neighbour, level, pos, next);
    }
}
