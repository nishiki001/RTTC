package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.HangingBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A map of the railway. Several side by side and above each other are one big map, which the one at the bottom left draws; the others do nothing.
 * It isn't a multiblock, because any rectangle will do and a single one works, too.
 */
public class MapBoardBlock extends HangingBlock implements EntityBlock {
    public static final MapCodec<MapBoardBlock> CODEC = simpleCodec(MapBoardBlock::new);
    static final int WIDEST = 8, HIGHEST = 5;
    private static final int INTERVAL = 20;

    /** How many boards belong to a map. */
    public record Size(int wide, int high) {}

    public MapBoardBlock(Properties properties) {
        super(properties, 0, 2);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<MapBoardBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** To the right, for whoever looks at it. */
    public static Direction right(BlockState state) {
        return state.getValue(FACING).getCounterClockWise();
    }

    /** Null if another one draws the map. What sticks out of the rectangle stays dark. */
    @Nullable
    static Size size(BlockGetter level, BlockPos pos, BlockState state) {
        Direction right = right(state);
        if (level.getBlockState(pos.relative(right, -1)) == state || level.getBlockState(pos.below()) == state) {
            return null;
        }
        int wide = 1, high = 1;
        while (wide < WIDEST && level.getBlockState(pos.relative(right, wide)) == state) {
            wide++;
        }
        while (high < HIGHEST && isRow(level, pos.above(high), state, wide)) {
            high++;
        }
        return new Size(wide, high);
    }

    private static boolean isRow(BlockGetter level, BlockPos first, BlockState state, int wide) {
        for (int i = 0; i < wide; i++) {
            if (level.getBlockState(first.relative(right(state), i)) != state) {
                return false;
            }
        }
        return true;
    }

    /** Only on walls. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return context.getClickedFace().getAxis().isVertical() ? null : super.getStateForPlacement(context);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MapBoardBlockEntity(pos, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    /** It may have to draw the map from now on. */
    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        level.scheduleTick(pos, this, 1);
        return super.updateShape(state, side, neighbour, level, pos, next);
    }

    /** Only the one that draws goes on. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof MapBoardBlockEntity board && board.look(level)) {
            level.scheduleTick(pos, this, INTERVAL);
        }
    }

    /** The next dimension with a railway. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            for (int down = 0; down < HIGHEST; down++) {
                for (int left = 0; left < WIDEST; left++) {
                    BlockPos first = pos.below(down).relative(right(state), -left);
                    Size size = level.getBlockState(first) == state ? size(level, first, state) : null;
                    if (size != null && left < size.wide && down < size.high && level.getBlockEntity(first) instanceof MapBoardBlockEntity board) {
                        board.turnPage(server);
                        return InteractionResult.CONSUME;
                    }
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
