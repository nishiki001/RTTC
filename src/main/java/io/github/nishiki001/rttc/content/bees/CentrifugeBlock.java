package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.kinetic.ProcessorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Spins wax and honey out of combs. */
public class CentrifugeBlock extends ProcessorBlock {
    public CentrifugeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CentrifugeBlockEntity(pos, state);
    }
}
