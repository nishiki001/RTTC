package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;

/** Holds a train as long as another one is on the rails ahead, up to the next signal; see {@link Signals}. Red while one waits, which is also a redstone signal. */
public class SignalRailBlock extends StraightRailBlock {
    public static final BooleanProperty RED = BlockStateProperties.POWERED;
    private static final int CHECK = 20;

    public SignalRailBlock(Properties properties) {
        super(NORMAL, properties);
        registerDefaultState(defaultBlockState().setValue(RED, false));
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return simpleCodec(SignalRailBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(RED);
    }

    static void show(Level level, BlockPos pos, boolean red) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof SignalRailBlock block && state.getValue(RED) != red) {
            level.setBlock(pos, state.setValue(RED, red), Block.UPDATE_ALL);
            level.updateNeighborsAt(pos.below(), block);
            if (red) {
                level.scheduleTick(pos, block, CHECK);
            }
        }
    }

    /** The train may have been taken away while it waited. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(RED)) {
            if (level.getEntitiesOfClass(AbstractMinecart.class, new AABB(pos)).isEmpty()) {
                show(level, pos, false);
            } else {
                level.scheduleTick(pos, this, CHECK);
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
        if (level instanceof ServerLevel server && !oldState.is(this)) {
            Signals.of(server).forgetLinks();
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        super.onRemove(state, level, pos, newState, moved);
        if (level instanceof ServerLevel server && !newState.is(this)) {
            Signals.of(server).forgetLinks();
            if (state.getValue(RED)) {
                level.updateNeighborsAt(pos.below(), this);
            }
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(RED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(RED) && side == Direction.UP ? 15 : 0;
    }
}
