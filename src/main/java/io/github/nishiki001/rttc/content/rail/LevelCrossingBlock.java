package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.machine.TurnableBlock;
import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Lowers its arm, blinks and rings while it gets a signal, and for a while after, because a train is longer than the rail that sees it. The arm only warns: nothing in the game could bump into it. */
public class LevelCrossingBlock extends TurnableBlock implements EntityBlock {
    /** Ticks between two strokes of the bell. */
    static final int STROKE = 10;
    /** So many strokes after the signal. */
    static final int AFTER = 6;
    /** Strokes until it opens; 0 when it is open. */
    public static final IntegerProperty CLOSED = IntegerProperty.create("closed", 0, AFTER);
    private static final VoxelShape SHAPE = box(5, 0, 5, 11, 24, 11);

    public LevelCrossingBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(CLOSED, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(LevelCrossingBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CLOSED);
    }

    /** The arm reaches away from whoever places it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!state.is(oldState.getBlock())) {
            if (state.getValue(CLOSED) > 0) {
                level.scheduleTick(pos, this, STROKE);
            } else {
                close(state, level, pos);
            }
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean movedByPiston) {
        close(state, level, pos);
    }

    private void close(BlockState state, Level level, BlockPos pos) {
        if (!level.isClientSide && state.getValue(CLOSED) == 0 && level.hasNeighborSignal(pos)) {
            level.setBlock(pos, state.setValue(CLOSED, AFTER), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, STROKE);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int left = level.hasNeighborSignal(pos) ? AFTER : state.getValue(CLOSED) - 1;
        if (left < 0) {
            return;
        }
        if (left != state.getValue(CLOSED)) {
            level.setBlock(pos, state.setValue(CLOSED, left), Block.UPDATE_CLIENTS);
        }
        if (left > 0) {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1, 0.9F);
            level.scheduleTick(pos, this, STROKE);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LevelCrossingBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide && type == ModBlockEntities.LEVEL_CROSSING.get() ? (l, pos, s, be) -> ((LevelCrossingBlockEntity) be).clientTick() : null;
    }
}
