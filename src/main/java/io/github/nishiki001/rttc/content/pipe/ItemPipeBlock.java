package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/** Carries items, which can be seen in it. Connects to other pipes and to everything with an inventory. An extractor also pulls items out. */
public class ItemPipeBlock extends PipeBlock implements EntityBlock {
    public static final MapCodec<ItemPipeBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.BOOL.fieldOf("extractor").forGetter(b -> b.extractor), propertiesCodec()).apply(i, ItemPipeBlock::new));

    public final boolean extractor;

    public ItemPipeBlock(boolean extractor, Properties properties) {
        super(4 / 16F, properties);
        this.extractor = extractor;
        BlockState state = this.stateDefinition.any();
        for (Direction side : Direction.values()) {
            state = state.setValue(PROPERTY_BY_DIRECTION.get(side), false);
        }
        registerDefaultState(state);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction side : Direction.values()) {
            BlockPos next = context.getClickedPos().relative(side);
            state = state.setValue(PROPERTY_BY_DIRECTION.get(side), connects(context.getLevel(), context.getLevel().getBlockState(next), next, side));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState nextState, LevelAccessor accessor, BlockPos pos, BlockPos next) {
        return accessor instanceof Level level ? state.setValue(PROPERTY_BY_DIRECTION.get(side), connects(level, nextState, next, side)) : state;
    }

    private static boolean connects(Level level, BlockState nextState, BlockPos next, Direction side) {
        return nextState.getBlock() instanceof ItemPipeBlock || level.getCapability(Capabilities.ItemHandler.BLOCK, next, side.getOpposite()) != null;
    }

    static boolean isConnected(BlockState state, Direction side) {
        return state.getValue(PROPERTY_BY_DIRECTION.get(side));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ItemPipeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.ITEM_PIPE.get()) {
            return null;
        }
        return level.isClientSide ? (l, pos, s, be) -> ((ItemPipeBlockEntity) be).clientTick() : (l, pos, s, be) -> ((ItemPipeBlockEntity) be).serverTick();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ItemPipeBlockEntity pipe) {
            pipe.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
