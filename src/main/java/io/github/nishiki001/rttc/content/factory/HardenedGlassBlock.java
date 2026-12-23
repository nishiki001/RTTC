package io.github.nishiki001.rttc.content.factory;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Glass for big machines: a window of many blocks has only one rim. The state says where more of it is. */
public class HardenedGlassBlock extends TransparentBlock {
    public static final MapCodec<HardenedGlassBlock> CODEC = simpleCodec(HardenedGlassBlock::new);

    public HardenedGlassBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any();
        for (Direction side : Direction.values()) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), false);
        }
        registerDefaultState(state);
    }

    @Override
    protected MapCodec<HardenedGlassBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST, PipeBlock.UP, PipeBlock.DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction side : Direction.values()) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), context.getLevel().getBlockState(context.getClickedPos().relative(side)).is(this));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState next, LevelAccessor level, BlockPos pos, BlockPos nextPos) {
        return state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), next.is(this));
    }
}
