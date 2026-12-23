package io.github.nishiki001.rttc.hearth;

import io.github.nishiki001.rttc.machine.TurnableBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Where bellows blow into a {@link HearthBlock hearth}: takes the place of a brick in the bottom layer, with the grate outwards. */
public class AirHatchBlock extends TurnableBlock {
    public static final MapCodec<AirHatchBlock> CODEC = simpleCodec(AirHatchBlock::new);

    public AirHatchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
}
