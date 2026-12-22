package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A fluid pipe that empties the tanks next to it, see {@link FluidExtractorBlockEntity}. */
public class FluidExtractorBlock extends FluidPipeBlock implements EntityBlock {
    public FluidExtractorBlock(Properties properties) {
        super(true, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(FluidExtractorBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidExtractorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != ModBlockEntities.FLUID_EXTRACTOR.get() ? null : (l, pos, s, be) -> ((FluidExtractorBlockEntity) be).serverTick();
    }
}
