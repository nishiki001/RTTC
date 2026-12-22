package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.ProcessorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Makes plates with less waste than by hand. Only steam turns it fast enough. */
public class TripHammerBlock extends ProcessorBlock {
    public TripHammerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TripHammerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((TripHammerBlockEntity) be).clientTick() : super.getTicker(level, state, type);
    }
}
