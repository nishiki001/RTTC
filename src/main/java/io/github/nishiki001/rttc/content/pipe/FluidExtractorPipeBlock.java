package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The same as {@link ExtractorPipeBlock} for fluids. The network never pushes into what it touches. */
public class FluidExtractorPipeBlock extends FluidPipeBlock implements EntityBlock {
    public FluidExtractorPipeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(FluidExtractorPipeBlock::new);
    }

    @Override
    protected boolean joins(Block pipe) {
        return !(pipe instanceof FluidExtractorPipeBlock);
    }

    @Override
    protected boolean reaches(Level level, BlockState nextState, BlockPos next, Direction side) {
        return ActuatorBlock.drives(nextState, side.getOpposite()) || super.reaches(level, nextState, next, side);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidExtractorPipeBlockEntity(pos, state);
    }
}
