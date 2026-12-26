package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Gives a redstone signal while something is in it, also while that has to wait. */
public class RedstonePipeBlock extends ItemPipeBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public RedstonePipeBlock(Properties properties) {
        super(PipeMaterial.REDSTONE, properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(RedstonePipeBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    protected BlockEntityType<? extends ItemPipeBlockEntity> type() {
        return ModBlockEntities.REDSTONE_PIPE.get();
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) ? 15 : 0;
    }
}
