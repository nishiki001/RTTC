package io.github.nishiki001.rttc.content.factory;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Changes its colours all the time, which costs nothing: they are an animated texture. A redstone signal switches it off. */
public class DiscoFloorBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public DiscoFloorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, true));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(DiscoFloorBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(LIT, !context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean movedByPiston) {
        if (!level.isClientSide && state.getValue(LIT) == level.hasNeighborSignal(pos)) {
            level.setBlock(pos, state.cycle(LIT), UPDATE_CLIENTS);
        }
    }
}
