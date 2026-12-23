package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.kinetic.ProcessorBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Spins wax and honey out of combs. The renderer draws the frames with the combs behind the glass. */
public class CentrifugeBlock extends ProcessorBlock {
    public CentrifugeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CentrifugeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((CentrifugeBlockEntity) be).clientTick(s) : super.getTicker(level, state, type);
    }
}
