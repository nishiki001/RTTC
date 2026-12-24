package io.github.nishiki001.rttc.content.gauge;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A wooden clock for the living room. While its bird is out it gives redstone, also through the wall behind it. */
public class CuckooClockBlock extends HangingBlock implements EntityBlock {
    public static final MapCodec<CuckooClockBlock> CODEC = simpleCodec(CuckooClockBlock::new);
    /** Whether the bird is out. */
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    public CuckooClockBlock(Properties properties) {
        super(properties, 2, 7);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected MapCodec<CuckooClockBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    /** Only on walls: its pendulum hangs down. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return context.getClickedFace().getAxis().isVertical() ? null : super.getStateForPlacement(context);
    }

    /** Calls once, and tells the time. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CuckooClockBlockEntity clock) {
            clock.call(1);
            player.displayClientMessage(StationClockBlock.time(level), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static void show(Level level, BlockPos pos, BlockState state) {
        level.setBlockAndUpdate(pos, state);
        level.updateNeighborsAt(behind(state, pos), state.getBlock());
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(OPEN) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return side == state.getValue(FACING) ? getSignal(state, level, pos, side) : 0;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.getValue(OPEN) && !newState.is(this)) {
            level.updateNeighborsAt(behind(state, pos), this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CuckooClockBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != ModBlockEntities.CUCKOO_CLOCK.get() ? null : (l, pos, s, clock) -> ((CuckooClockBlockEntity) clock).serverTick();
    }
}
