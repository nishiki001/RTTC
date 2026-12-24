package io.github.nishiki001.rttc.content.gauge;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.HangingBlock;
import java.util.Locale;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Shows the time of day. Nine of them in a square become one big clock, until one of them is gone. The client moves the hands. */
public class StationClockBlock extends HangingBlock implements EntityBlock {
    public static final MapCodec<StationClockBlock> CODEC = simpleCodec(StationClockBlock::new);
    /** Of a big clock, from 1 at its top left; 0 for a small one. */
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 9);
    public static final int SMALL = 0, MIDDLE = 5;
    private static final int SIDE = 3, PARTS = SIDE * SIDE;
    private static final long HOUR = 1000, DAWN = 6;

    public StationClockBlock(Properties properties) {
        super(properties, 0, 2);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, SMALL));
    }

    /** From 0 to 24, for a level's day time. */
    public static float hours(long dayTime) {
        return (dayTime + DAWN * HOUR) % (24 * HOUR) / (float) HOUR;
    }

    /** What a clock says when somebody asks it. */
    static Component time(Level level) {
        float hours = hours(level.getDayTime());
        return Component.translatable("message.rttc.station_clock", String.format(Locale.ROOT, "%d:%02d", (int) hours, (int) (hours % 1 * 60)));
    }

    @Override
    protected MapCodec<StationClockBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    /** Only on walls: on a floor nobody knows where twelve o'clock is. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return context.getClickedFace().getAxis().isVertical() ? null : super.getStateForPlacement(context);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StationClockBlockEntity(pos, state);
    }

    /** Where another part is, if this one is here. */
    private static BlockPos part(BlockPos pos, Direction facing, int from, int to) {
        return pos.relative(facing.getCounterClockWise(), (to - 1) % SIDE - (from - 1) % SIDE).below((to - 1) / SIDE - (from - 1) / SIDE);
    }

    /** Changes the parts of the big clock around the one that is here. */
    private void set(Level level, BlockPos pos, Direction facing, int here, boolean big) {
        for (int i = 1; i <= PARTS; i++) {
            BlockPos at = part(pos, facing, here, i);
            BlockState state = level.isLoaded(at) ? level.getBlockState(at) : null;
            if (state != null && state.is(this) && state.getValue(FACING) == facing && state.getValue(PART) == (big ? SMALL : i)) {
                level.setBlock(at, state.setValue(PART, big ? i : SMALL), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (level.isClientSide || old.is(this) || state.getValue(PART) != SMALL || state.getValue(FACING).getAxis().isVertical()) {
            return;
        }
        BiPredicate<Integer, Integer> fits = (here, part) -> {
            BlockPos at = part(pos, state.getValue(FACING), here, part);
            return level.isLoaded(at) && level.getBlockState(at) == state;
        };
        for (int here = 1; here <= PARTS; here++) {
            boolean all = true;
            for (int part = 1; part <= PARTS && all; part++) {
                all = fits.test(here, part);
            }
            if (all) {
                set(level, pos, state.getValue(FACING), here, true);
                return;
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (!level.isClientSide && !next.is(this) && state.getValue(PART) != SMALL) {
            set(level, pos, state.getValue(FACING), state.getValue(PART), false);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.displayClientMessage(time(level), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
